package be.kdg.cargoair.flights.domain;

import java.util.UUID;

// load planning gets the same uuid through the flight events
public record FlightId(UUID uuid) {

    public FlightId {
        if (uuid == null) {
            throw new IllegalArgumentException("Flight id must not be null");
        }
    }

    public static FlightId create() {
        return new FlightId(UUID.randomUUID());
    }

    public static FlightId of(UUID uuid) {
        return new FlightId(uuid);
    }
}
