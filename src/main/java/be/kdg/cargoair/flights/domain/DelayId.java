package be.kdg.cargoair.flights.domain;

import java.util.UUID;

public record DelayId(UUID uuid) {

    public DelayId {
        if (uuid == null) {
            throw new IllegalArgumentException("Delay id must not be null");
        }
    }

    public static DelayId create() {
        return new DelayId(UUID.randomUUID());
    }

    public static DelayId of(UUID uuid) {
        return new DelayId(uuid);
    }
}
