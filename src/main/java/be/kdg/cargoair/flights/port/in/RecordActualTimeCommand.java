package be.kdg.cargoair.flights.port.in;

import be.kdg.cargoair.flights.domain.FlightId;

import java.time.Instant;

// the ATD or the ATA, the use case decides which one
public record RecordActualTimeCommand(FlightId flightId, Instant time) {

    public RecordActualTimeCommand {
        if (flightId == null || time == null) {
            throw new IllegalArgumentException("Flight id and time must not be null");
        }
    }
}
