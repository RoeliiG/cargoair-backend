package be.kdg.cargoair.flights.adapter.in.rest;

import be.kdg.cargoair.flights.domain.DelayCode;

public record DelayCodeResponse(int code, String description) {

    public static DelayCodeResponse from(DelayCode delayCode) {
        return new DelayCodeResponse(delayCode.getNumber(), delayCode.getDescription());
    }
}
