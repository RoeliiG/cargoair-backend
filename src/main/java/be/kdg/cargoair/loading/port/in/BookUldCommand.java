package be.kdg.cargoair.loading.port.in;

import be.kdg.cargoair.common.Airport;
import be.kdg.cargoair.loading.domain.UldCode;
import be.kdg.cargoair.loading.domain.Weight;

import java.util.UUID;

// the cargo feed only gives the day of the month, the use case finds the full date
public record BookUldCommand(UUID messageId, String flightNumber, int dayOfMonth, Airport departureAirport,
                             UldCode code, Weight weight, Airport destination) {

    public BookUldCommand {
        if (messageId == null || flightNumber == null || departureAirport == null || code == null
                || weight == null || destination == null) {
            throw new IllegalArgumentException("Every field of a booking is required");
        }
    }
}
