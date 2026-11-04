package be.kdg.cargoair.loading.port.in;

import be.kdg.cargoair.loading.domain.FlightId;

import java.time.Instant;
import java.util.UUID;

public record EstimateDepartureCommand(UUID messageId, FlightId flightId, long sequence, Instant etd) {

    public EstimateDepartureCommand {
        if (messageId == null || flightId == null || etd == null) {
            throw new IllegalArgumentException("Message id, flight id and ETD must not be null");
        }
    }
}
