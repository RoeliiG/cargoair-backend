package be.kdg.cargoair.flights.adapter.in.listeners;

import be.kdg.cargoair.common.messages.FlightCreatedEvent;
import be.kdg.cargoair.common.messages.ScheduleMessage;
import be.kdg.cargoair.flights.port.in.FindFlightsQuery;
import be.kdg.cargoair.flights.port.in.FlightFilter;
import be.kdg.cargoair.flights.port.out.FlightLoadPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.modulith.test.PublishedEvents;
import org.springframework.modulith.test.PublishedEventsExtension;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

// rolled back after each test, so nothing reaches RabbitMQ and it can run again and again
@SpringBootTest(properties = {
        "spring.rabbitmq.listener.simple.auto-startup=false",
        "spring.modulith.events.republish-outstanding-events-on-restart=false"})
@Transactional
@ExtendWith(PublishedEventsExtension.class)
class ScheduleFlightsIntegrationTest {

    @Autowired
    private ScheduleFeedListenerAdapter listener;

    @Autowired
    private FlightLoadPort flightLoadPort;

    @Autowired
    private FindFlightsQuery findFlightsQuery;

    // monday 4 to sunday 10 January 2027: three flights
    private final ScheduleMessage message = new ScheduleMessage(LocalDate.of(2027, 1, 4), LocalDate.of(2027, 1, 10),
            List.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY), LocalTime.of(6, 30),
            LocalTime.of(9, 45), "HJ221", "BRU", "ATH", "SXBAA");

    @Test
    void scheduleCreatesTheFlightsAndAnnouncesEach(PublishedEvents events) {
        listener.handleSchedule(message);

        assertEquals(1, flightsOn(LocalDate.of(2027, 1, 4)));
        assertEquals(1, flightsOn(LocalDate.of(2027, 1, 6)));
        assertEquals(1, flightsOn(LocalDate.of(2027, 1, 8)));
        assertEquals(0, flightsOn(LocalDate.of(2027, 1, 5)));
        assertThat(events.ofType(FlightCreatedEvent.class)).hasSize(3);
    }

    @Test
    void sameScheduleAgainAddsNothing(PublishedEvents events) {
        listener.handleSchedule(message);
        listener.handleSchedule(message);

        assertEquals(1, flightsOn(LocalDate.of(2027, 1, 4)));
        assertThat(events.ofType(FlightCreatedEvent.class)).hasSize(3);
    }

    // 23:30 UTC on 4 January is 00:30 on 5 January in Brussels
    @Test
    void flightJustAfterMidnightInBrusselsIsListedOnThatDay() {
        listener.handleSchedule(new ScheduleMessage(LocalDate.of(2027, 1, 4), LocalDate.of(2027, 1, 4),
                List.of(DayOfWeek.MONDAY), LocalTime.of(23, 30), LocalTime.of(6, 0), "HJ222", "BRU", "ATH", "SXBAA"));

        assertEquals(0, findFlightsQuery.findFlights(hj222On(LocalDate.of(2027, 1, 4))).size());
        assertEquals(1, findFlightsQuery.findFlights(hj222On(LocalDate.of(2027, 1, 5))).size());
    }

    private FlightFilter hj222On(LocalDate date) {
        return new FlightFilter("HJ222", date, null, null, null);
    }

    private int flightsOn(LocalDate date) {
        return flightLoadPort.loadScheduledBetween(date.atStartOfDay().toInstant(ZoneOffset.UTC),
                date.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC)).size();
    }
}
