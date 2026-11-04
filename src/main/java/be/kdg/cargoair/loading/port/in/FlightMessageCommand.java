package be.kdg.cargoair.loading.port.in;

import be.kdg.cargoair.loading.domain.FlightId;

import java.util.UUID;

// for the flight events that only say something happened to the flight
public record FlightMessageCommand(UUID messageId, FlightId flightId, long sequence) {

    public FlightMessageCommand {
        if (messageId == null || flightId == null) {
            throw new IllegalArgumentException("Message id and flight id must not be null");
        }
    }
}
