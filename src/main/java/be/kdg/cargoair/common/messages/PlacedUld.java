package be.kdg.cargoair.common.messages;

import java.math.BigDecimal;

public record PlacedUld(String uldCode, String position, BigDecimal weight, String weightUnit, String destination) {
}
