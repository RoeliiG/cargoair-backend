package be.kdg.cargoair.flights.port.out;

import be.kdg.cargoair.flights.domain.Flight;

public interface FlightUpdatePort {

    void update(Flight flight);

    void delete(Flight flight);
}
