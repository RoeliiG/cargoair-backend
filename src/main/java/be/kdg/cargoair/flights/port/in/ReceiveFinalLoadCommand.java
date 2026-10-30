package be.kdg.cargoair.flights.port.in;

import be.kdg.cargoair.flights.domain.FlightId;

import java.util.UUID;

// the message id is only kept for the log lines
public record ReceiveFinalLoadCommand(UUID messageId, FlightId flightId) {

    public ReceiveFinalLoadCommand {
        if (messageId == null || flightId == null) {
            throw new IllegalArgumentException("Message id and flight id must not be null");
        }
    }
}
