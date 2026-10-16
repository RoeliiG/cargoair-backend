package be.kdg.cargoair.common.messages;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

// CPM, only the ulds that have a position
public record LoadDeclaredFinalEvent(UUID messageId, Instant producedAt, int formatVersion,
                                     UUID flightId, String flightNumber, LocalDate scheduledDepartureDate,
                                     String departureAirport, List<PlacedUld> ulds)
        implements IntegrationMessage {

    public static final int FORMAT_VERSION = 1;

    public LoadDeclaredFinalEvent {
        ulds = List.copyOf(ulds);
    }

    public LoadDeclaredFinalEvent(UUID flightId, String flightNumber, LocalDate scheduledDepartureDate,
                                  String departureAirport, List<PlacedUld> ulds) {
        this(UUID.randomUUID(), Instant.now(), FORMAT_VERSION, flightId, flightNumber, scheduledDepartureDate,
                departureAirport, ulds);
    }
}
