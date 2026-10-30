package be.kdg.cargoair.flights.port.in;

import be.kdg.cargoair.flights.domain.Flight;

import java.util.List;

public interface FindFlightsQuery {

    List<Flight> findFlights(FlightFilter filter);
}
