package be.kdg.cargoair.flights.adapter.in.rest;

import be.kdg.cargoair.flights.domain.Delay;
import be.kdg.cargoair.flights.domain.DelayKind;

import java.util.UUID;

public record DelayResponse(UUID delayId, DelayKind kind, int minutes, int code, String description) {

    public static DelayResponse from(Delay delay) {
        return new DelayResponse(delay.getId().uuid(), delay.getKind(), delay.getMinutes(),
                delay.getCode().getNumber(), delay.getDescription());
    }
}
