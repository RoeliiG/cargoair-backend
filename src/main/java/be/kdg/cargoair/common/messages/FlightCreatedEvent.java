package be.kdg.cargoair.common.messages;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

// FLM for partners, also tells the loading module about a new flight
public record FlightCreatedEvent(UUID messageId, Instant producedAt, int formatVersion,
                                 UUID flightId, long sequence, String flightNumber, LocalDate scheduledDepartureDate,
                                 String departureAirport, String arrivalAirport, String aircraftRegistration,
                                 Instant std, Instant sta)
        implements IntegrationMessage {

    public static final int FORMAT_VERSION = 1;

    public FlightCreatedEvent(UUID flightId, long sequence, String flightNumber, LocalDate scheduledDepartureDate,
                              String departureAirport, String arrivalAirport, String aircraftRegistration,
                              Instant std, Instant sta) {
        this(UUID.randomUUID(), Instant.now(), FORMAT_VERSION, flightId, sequence, flightNumber, scheduledDepartureDate,
                departureAirport, arrivalAirport, aircraftRegistration, std, sta);
    }
}
