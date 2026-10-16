package be.kdg.cargoair.common.messages;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

// partners receive this as an MVT-AD telegram
public record FlightDepartedEvent(UUID messageId, Instant producedAt, int formatVersion,
                                  UUID flightId, long sequence, String flightNumber, LocalDate scheduledDepartureDate,
                                  String departureAirport, String aircraftRegistration, Instant atd)
        implements IntegrationMessage {

    public static final int FORMAT_VERSION = 1;

    public FlightDepartedEvent(UUID flightId, long sequence, String flightNumber, LocalDate scheduledDepartureDate,
                               String departureAirport, String aircraftRegistration, Instant atd) {
        this(UUID.randomUUID(), Instant.now(), FORMAT_VERSION, flightId, sequence, flightNumber, scheduledDepartureDate,
                departureAirport, aircraftRegistration, atd);
    }
}
