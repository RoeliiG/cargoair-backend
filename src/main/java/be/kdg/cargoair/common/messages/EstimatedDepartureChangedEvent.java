package be.kdg.cargoair.common.messages;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

// partners receive this as an MVT-ED telegram
public record EstimatedDepartureChangedEvent(UUID messageId, Instant producedAt, int formatVersion,
                                             UUID flightId, long sequence, String flightNumber,
                                             LocalDate scheduledDepartureDate, String departureAirport,
                                             String aircraftRegistration, Instant etd)
        implements IntegrationMessage {

    public static final int FORMAT_VERSION = 1;

    public EstimatedDepartureChangedEvent(UUID flightId, long sequence, String flightNumber,
                                          LocalDate scheduledDepartureDate, String departureAirport,
                                          String aircraftRegistration, Instant etd) {
        this(UUID.randomUUID(), Instant.now(), FORMAT_VERSION, flightId, sequence, flightNumber, scheduledDepartureDate,
                departureAirport, aircraftRegistration, etd);
    }
}
