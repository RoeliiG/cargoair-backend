package be.kdg.cargoair.flights.port.in;

import be.kdg.cargoair.flights.domain.FlightPolicy;

public interface UpdateFlightPolicyUseCase {

    FlightPolicy updateFlightPolicy(UpdateFlightPolicyCommand command);
}
