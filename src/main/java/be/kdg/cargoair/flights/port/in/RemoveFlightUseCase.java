package be.kdg.cargoair.flights.port.in;

import be.kdg.cargoair.flights.domain.FlightId;

public interface RemoveFlightUseCase {

    void removeFlight(FlightId flightId);
}
