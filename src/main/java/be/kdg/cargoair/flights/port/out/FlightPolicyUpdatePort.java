package be.kdg.cargoair.flights.port.out;

import be.kdg.cargoair.flights.domain.FlightPolicy;

public interface FlightPolicyUpdatePort {

    void update(FlightPolicy policy);
}
