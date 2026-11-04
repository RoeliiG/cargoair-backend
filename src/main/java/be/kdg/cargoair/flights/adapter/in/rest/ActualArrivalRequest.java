package be.kdg.cargoair.flights.adapter.in.rest;

import java.time.Instant;

public record ActualArrivalRequest(Instant ata) {

    public ActualArrivalRequest {
        if (ata == null) {
            throw new IllegalArgumentException("ata is required");
        }
    }
}
