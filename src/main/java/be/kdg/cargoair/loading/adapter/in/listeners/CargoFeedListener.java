package be.kdg.cargoair.loading.adapter.in.listeners;

import be.kdg.cargoair.common.Airport;
import be.kdg.cargoair.common.messages.UldMessage;
import be.kdg.cargoair.loading.adapter.config.LoadingRabbitTopology;
import be.kdg.cargoair.loading.domain.UldCode;
import be.kdg.cargoair.loading.domain.Weight;
import be.kdg.cargoair.loading.domain.WeightUnit;
import be.kdg.cargoair.loading.port.in.BookUldCommand;
import be.kdg.cargoair.loading.port.in.BookUldUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

// a booking that fails (bad values, unknown flight) is retried and then set aside in the dead letter queue
@Component
@RequiredArgsConstructor
class CargoFeedListener {

    private final BookUldUseCase bookUldUseCase;

    @RabbitListener(queues = LoadingRabbitTopology.CARGO_FEED_QUEUE)
    void uldBooked(UldMessage message) {
        Weight weight = new Weight(message.weight(), WeightUnit.valueOf(message.weightUnit()));
        bookUldUseCase.bookUld(new BookUldCommand(message.messageId(), message.flightNumber(), message.dayOfMonth(),
                new Airport(message.departureAirport()), new UldCode(message.uldCode()), weight,
                new Airport(message.destination())));
    }
}
