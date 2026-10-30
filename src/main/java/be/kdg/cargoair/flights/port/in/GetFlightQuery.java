package be.kdg.cargoair.flights.port.in;

import be.kdg.cargoair.flights.domain.Flight;
import be.kdg.cargoair.flights.domain.FlightId;

public interface GetFlightQuery {

    Flight getFlight(FlightId flightId);
}
