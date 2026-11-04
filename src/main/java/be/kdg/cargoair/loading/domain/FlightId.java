package be.kdg.cargoair.loading.domain;

import java.util.UUID;

// the same uuid as in flight planning, it comes with the flight events
public record FlightId(UUID uuid) {

    public FlightId {
        if (uuid == null) {
            throw new IllegalArgumentException("Flight id must not be null");
        }
    }

    public static FlightId of(UUID uuid) {
        return new FlightId(uuid);
    }
}
