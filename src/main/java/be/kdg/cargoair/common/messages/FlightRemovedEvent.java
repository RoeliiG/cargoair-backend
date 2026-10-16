package be.kdg.cargoair.common.messages;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

// the flight passed its retention period, its load goes with it
public record FlightRemovedEvent(UUID messageId, Instant producedAt, int formatVersion,
                                 UUID flightId, long sequence, String flightNumber, LocalDate scheduledDepartureDate,
                                 String departureAirport)
        implements IntegrationMessage {

    public static final int FORMAT_VERSION = 1;

    public FlightRemovedEvent(UUID flightId, long sequence, String flightNumber, LocalDate scheduledDepartureDate,
                              String departureAirport) {
        this(UUID.randomUUID(), Instant.now(), FORMAT_VERSION, flightId, sequence, flightNumber, scheduledDepartureDate,
                departureAirport);
    }
}
