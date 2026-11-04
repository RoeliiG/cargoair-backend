package be.kdg.cargoair.loading.adapter.in.listeners;

import be.kdg.cargoair.common.Airport;
import be.kdg.cargoair.common.FlightKey;
import be.kdg.cargoair.common.messages.EstimatedDepartureChangedEvent;
import be.kdg.cargoair.common.messages.FlightCreatedEvent;
import be.kdg.cargoair.common.messages.FlightDepartedEvent;
import be.kdg.cargoair.common.messages.FlightRemovedEvent;
import be.kdg.cargoair.loading.adapter.config.LoadingRabbitTopology;
import be.kdg.cargoair.loading.domain.FlightId;
import be.kdg.cargoair.loading.port.in.AnnounceFlightCommand;
import be.kdg.cargoair.loading.port.in.AnnounceFlightUseCase;
import be.kdg.cargoair.loading.port.in.EstimateDepartureCommand;
import be.kdg.cargoair.loading.port.in.EstimateDepartureUseCase;
import be.kdg.cargoair.loading.port.in.FlightMessageCommand;
import be.kdg.cargoair.loading.port.in.MarkDepartedUseCase;
import be.kdg.cargoair.loading.port.in.RemoveLoadingFlightUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

// one queue with four kinds of event, the type header picks the handler
@Component
@RabbitListener(queues = LoadingRabbitTopology.FLIGHTS_EVENTS_QUEUE)
@RequiredArgsConstructor
class FlightEventsListener {

    private final AnnounceFlightUseCase announceFlightUseCase;
    private final EstimateDepartureUseCase estimateDepartureUseCase;
    private final MarkDepartedUseCase markDepartedUseCase;
    private final RemoveLoadingFlightUseCase removeLoadingFlightUseCase;

    @RabbitHandler
    void flightCreated(FlightCreatedEvent event) {
        FlightKey key = new FlightKey(event.flightNumber(), event.scheduledDepartureDate(),
                new Airport(event.departureAirport()));
        announceFlightUseCase.announceFlight(new AnnounceFlightCommand(event.messageId(), FlightId.of(event.flightId()),
                event.sequence(), key, new Airport(event.arrivalAirport()), event.std()));
    }

    @RabbitHandler
    void departureEstimated(EstimatedDepartureChangedEvent event) {
        estimateDepartureUseCase.estimateDeparture(new EstimateDepartureCommand(event.messageId(),
                FlightId.of(event.flightId()), event.sequence(), event.etd()));
    }

    @RabbitHandler
    void flightDeparted(FlightDepartedEvent event) {
        markDepartedUseCase.markDeparted(new FlightMessageCommand(event.messageId(), FlightId.of(event.flightId()),
                event.sequence()));
    }

    @RabbitHandler
    void flightRemoved(FlightRemovedEvent event) {
        removeLoadingFlightUseCase.removeFlight(new FlightMessageCommand(event.messageId(),
                FlightId.of(event.flightId()), event.sequence()));
    }
}
