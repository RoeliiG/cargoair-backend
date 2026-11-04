package be.kdg.cargoair.flights.adapter.in.rest;

import java.time.Instant;

public record ActualDepartureRequest(Instant atd) {

    public ActualDepartureRequest {
        if (atd == null) {
            throw new IllegalArgumentException("atd is required");
        }
    }
}
