package be.kdg.cargoair.loading.adapter.in.rest;

import be.kdg.cargoair.loading.domain.Uld;

import java.math.BigDecimal;

// position is null while the uld is not on the deck
public record UldResponse(String code, BigDecimal weight, String weightUnit, String destination, String position) {

    public static UldResponse from(Uld uld) {
        String position = uld.isPlaced() ? uld.position().code() : null;
        return new UldResponse(uld.code().code(), uld.weight().value(), uld.weight().unit().name(),
                uld.destination().code(), position);
    }
}
