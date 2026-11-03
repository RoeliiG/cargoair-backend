package be.kdg.cargoair.flights.adapter.in.listeners;

import be.kdg.cargoair.common.Airport;
import be.kdg.cargoair.common.messages.ScheduleMessage;
import be.kdg.cargoair.flights.adapter.config.FlightsRabbitTopology;
import be.kdg.cargoair.flights.domain.FlightSchedule;
import be.kdg.cargoair.flights.port.in.ScheduleFlightsCommand;
import be.kdg.cargoair.flights.port.in.ScheduleFlightsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

// an invalid schedule throws, after the retries Spring moves it to the dead-letter queue
@Component
@RequiredArgsConstructor
class ScheduleFeedListenerAdapter {

    private final ScheduleFlightsUseCase scheduleFlightsUseCase;

    @RabbitListener(queues = FlightsRabbitTopology.SCHEDULE_FEED_QUEUE)
    void handleSchedule(ScheduleMessage message) {
        FlightSchedule schedule = new FlightSchedule(message.periodFrom(), message.periodTo(), message.weekdays(),
                message.departureTime(), message.arrivalTime(), message.flightNumber(),
                new Airport(message.departureAirport()), new Airport(message.arrivalAirport()),
                message.aircraftRegistration());

        scheduleFlightsUseCase.scheduleFlights(new ScheduleFlightsCommand(message.messageId(), schedule));
    }
}
