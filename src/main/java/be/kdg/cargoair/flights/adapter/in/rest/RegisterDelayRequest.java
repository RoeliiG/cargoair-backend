package be.kdg.cargoair.flights.adapter.in.rest;

import be.kdg.cargoair.flights.domain.DelayKind;

// code is the IATA number, for example 93
public record RegisterDelayRequest(DelayKind kind, Integer minutes, Integer code, String description) {

    public RegisterDelayRequest {
        if (kind == null || minutes == null || code == null) {
            throw new IllegalArgumentException("kind, minutes and code are required");
        }
    }
}
