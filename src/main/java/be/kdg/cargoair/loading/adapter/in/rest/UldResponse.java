package be.kdg.cargoair.loading.adapter.in.rest;

import be.kdg.cargoair.loading.domain.Uld;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

// position is null while the uld is not on the deck, blockedBy holds the codes of the ulds in its way
public record UldResponse(String code, BigDecimal weight, String weightUnit, String destination, String position,
                          List<String> blockedBy) {

    public static UldResponse from(Uld uld, List<Uld> blockers) {
        String position = uld.isPlaced() ? uld.position().code() : null;
        List<String> blockedBy = new ArrayList<>();
        for (Uld blocker : blockers) {
            blockedBy.add(blocker.code().code());
        }
        return new UldResponse(uld.code().code(), uld.weight().value(), uld.weight().unit().name(),
                uld.destination().code(), position, blockedBy);
    }
}
