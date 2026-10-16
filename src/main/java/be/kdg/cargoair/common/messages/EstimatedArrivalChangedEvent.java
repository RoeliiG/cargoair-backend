package be.kdg.cargoair.common.messages;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

// partners receive this as an MVT-EA telegram
public record EstimatedArrivalChangedEvent(UUID messageId, Instant producedAt, int formatVersion,
                                           UUID flightId, long sequence, String flightNumber,
                                           LocalDate scheduledDepartureDate, String arrivalAirport,
                                           String aircraftRegistration, Instant eta)
        implements IntegrationMessage {

    public static final int FORMAT_VERSION = 1;

    public EstimatedArrivalChangedEvent(UUID flightId, long sequence, String flightNumber,
                                        LocalDate scheduledDepartureDate, String arrivalAirport,
                                        String aircraftRegistration, Instant eta) {
        this(UUID.randomUUID(), Instant.now(), FORMAT_VERSION, flightId, sequence, flightNumber, scheduledDepartureDate,
                arrivalAirport, aircraftRegistration, eta);
    }
}
