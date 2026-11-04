package be.kdg.cargoair.loading.port.in;

import be.kdg.cargoair.common.Airport;
import be.kdg.cargoair.common.FlightKey;
import be.kdg.cargoair.loading.domain.FlightId;

import java.time.Instant;
import java.util.UUID;

// the message id is only kept for the log lines
public record AnnounceFlightCommand(UUID messageId, FlightId flightId, long sequence, FlightKey key,
                                    Airport destination, Instant std) {

    public AnnounceFlightCommand {
        if (messageId == null || flightId == null || key == null || destination == null || std == null) {
            throw new IllegalArgumentException("Message id, flight id, key, destination and STD must not be null");
        }
    }
}
