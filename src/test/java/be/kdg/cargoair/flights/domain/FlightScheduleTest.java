package be.kdg.cargoair.flights.domain;

import be.kdg.cargoair.common.Airport;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FlightScheduleTest {

    private final Airport brussels = new Airport("BRU");
    private final Airport newYork = new Airport("JFK");

    private FlightSchedule schedule(LocalDate from, LocalDate to, List<DayOfWeek> weekdays,
                                    LocalTime departureTime, LocalTime arrivalTime) {
        return new FlightSchedule(from, to, weekdays, departureTime, arrivalTime,
                "HJ221", brussels, newYork, "SXBAA");
    }

    @Test
    void oneFlightForEveryListedWeekdayInThePeriod() {
        FlightSchedule schedule = schedule(LocalDate.of(2027, 1, 4), LocalDate.of(2027, 1, 17),
                List.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY), LocalTime.of(8, 0), LocalTime.of(16, 30));

        List<PlannedFlight> flights = schedule.plannedFlights();

        assertEquals(4, flights.size());
        assertEquals(Instant.parse("2027-01-04T08:00:00Z"), flights.get(0).std());
        assertEquals(Instant.parse("2027-01-06T08:00:00Z"), flights.get(1).std());
        assertEquals(Instant.parse("2027-01-11T08:00:00Z"), flights.get(2).std());
        assertEquals(Instant.parse("2027-01-13T08:00:00Z"), flights.get(3).std());
        assertEquals(Instant.parse("2027-01-04T16:30:00Z"), flights.get(0).sta());
    }

    @Test
    void bothEndsOfThePeriodAreIncluded() {
        FlightSchedule schedule = schedule(LocalDate.of(2027, 1, 4), LocalDate.of(2027, 1, 11),
                List.of(DayOfWeek.MONDAY), LocalTime.of(8, 0), LocalTime.of(16, 30));

        List<PlannedFlight> flights = schedule.plannedFlights();

        assertEquals(2, flights.size());
        assertEquals(Instant.parse("2027-01-04T08:00:00Z"), flights.get(0).std());
        assertEquals(Instant.parse("2027-01-11T08:00:00Z"), flights.get(1).std());
    }

    @Test
    void arrivalBeforeTheDepartureTimeIsOnTheNextDay() {
        FlightSchedule schedule = schedule(LocalDate.of(2027, 1, 4), LocalDate.of(2027, 1, 4),
                List.of(DayOfWeek.MONDAY), LocalTime.of(22, 30), LocalTime.of(1, 10));

        PlannedFlight flight = schedule.plannedFlights().getFirst();

        assertEquals(Instant.parse("2027-01-04T22:30:00Z"), flight.std());
        assertEquals(Instant.parse("2027-01-05T01:10:00Z"), flight.sta());
    }

    @Test
    void arrivalAtTheDepartureTimeIsOnTheNextDay() {
        FlightSchedule schedule = schedule(LocalDate.of(2027, 1, 4), LocalDate.of(2027, 1, 4),
                List.of(DayOfWeek.MONDAY), LocalTime.of(10, 0), LocalTime.of(10, 0));

        PlannedFlight flight = schedule.plannedFlights().getFirst();

        assertEquals(Instant.parse("2027-01-05T10:00:00Z"), flight.sta());
    }

    @Test
    void periodInTheWrongOrderIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> schedule(LocalDate.of(2027, 1, 10),
                LocalDate.of(2027, 1, 5), List.of(DayOfWeek.MONDAY), LocalTime.of(8, 0), LocalTime.of(16, 30)));
    }

    @Test
    void periodLongerThanOneYearIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> schedule(LocalDate.of(2026, 1, 4),
                LocalDate.of(2062, 1, 4), List.of(DayOfWeek.MONDAY), LocalTime.of(8, 0), LocalTime.of(16, 30)));
    }

    @Test
    void sameDepartureAndArrivalAirportIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new FlightSchedule(LocalDate.of(2027, 1, 4),
                LocalDate.of(2027, 1, 17), List.of(DayOfWeek.MONDAY), LocalTime.of(8, 0), LocalTime.of(16, 30),
                "HJ221", brussels, brussels, "SXBAA"));
    }

}
