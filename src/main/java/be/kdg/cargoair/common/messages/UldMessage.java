package be.kdg.cargoair.common.messages;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

// ULD message from the cargo feed, the flight is given by its day of the month only
public record UldMessage(UUID messageId, Instant producedAt, int formatVersion,
                         String flightNumber, int dayOfMonth, String departureAirport,
                         String uldCode, BigDecimal weight, String weightUnit, String destination)
        implements IntegrationMessage {

    public static final int FORMAT_VERSION = 1;

    public UldMessage(String flightNumber, int dayOfMonth, String departureAirport,
                      String uldCode, BigDecimal weight, String weightUnit, String destination) {
        this(UUID.randomUUID(), Instant.now(), FORMAT_VERSION, flightNumber, dayOfMonth, departureAirport,
                uldCode, weight, weightUnit, destination);
    }
}
