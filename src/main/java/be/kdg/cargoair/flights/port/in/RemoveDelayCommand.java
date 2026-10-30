package be.kdg.cargoair.flights.port.in;

import be.kdg.cargoair.flights.domain.DelayId;
import be.kdg.cargoair.flights.domain.FlightId;

public record RemoveDelayCommand(FlightId flightId, DelayId delayId) {

    public RemoveDelayCommand {
        if (flightId == null || delayId == null) {
            throw new IllegalArgumentException("Flight id and delay id must not be null");
        }
    }
}
