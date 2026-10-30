package be.kdg.cargoair.flights.port.in;

import be.kdg.cargoair.flights.domain.DelayCode;
import be.kdg.cargoair.flights.domain.DelayKind;
import be.kdg.cargoair.flights.domain.FlightId;

// minutes and description are checked by Delay
public record RegisterDelayCommand(FlightId flightId, DelayKind kind, int minutes, DelayCode code,
                                   String description) {

    public RegisterDelayCommand {
        if (flightId == null || kind == null || code == null) {
            throw new IllegalArgumentException("Flight id, kind and code must not be null");
        }
    }
}
