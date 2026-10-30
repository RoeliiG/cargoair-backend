package be.kdg.cargoair.flights.core;

import be.kdg.cargoair.flights.domain.FlightPolicy;
import be.kdg.cargoair.flights.port.in.GetFlightPolicyQuery;
import be.kdg.cargoair.flights.port.out.FlightPolicyLoadPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
class DefaultGetFlightPolicyQuery implements GetFlightPolicyQuery {

    private final FlightPolicyLoadPort flightPolicyLoadPort;

    @Override
    @Transactional(readOnly = true)
    public FlightPolicy getFlightPolicy() {
        return flightPolicyLoadPort.load();
    }
}
