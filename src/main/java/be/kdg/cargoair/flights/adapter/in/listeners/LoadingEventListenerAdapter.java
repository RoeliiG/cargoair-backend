package be.kdg.cargoair.flights.adapter.in.listeners;

import be.kdg.cargoair.common.messages.LoadDeclaredFinalEvent;
import be.kdg.cargoair.flights.adapter.config.FlightsRabbitTopology;
import be.kdg.cargoair.flights.domain.FlightId;
import be.kdg.cargoair.flights.port.in.ReceiveFinalLoadCommand;
import be.kdg.cargoair.flights.port.in.ReceiveFinalLoadUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

// the CPM of load planning, after it the departure of the flight can be recorded
@Component
@RequiredArgsConstructor
class LoadingEventListenerAdapter {

    private final ReceiveFinalLoadUseCase receiveFinalLoadUseCase;

    @RabbitListener(queues = FlightsRabbitTopology.LOADING_EVENTS_QUEUE)
    void handleFinalLoad(LoadDeclaredFinalEvent event) {
        receiveFinalLoadUseCase.receiveFinalLoad(
                new ReceiveFinalLoadCommand(event.messageId(), FlightId.of(event.flightId())));
    }
}
