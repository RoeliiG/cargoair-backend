package be.kdg.cargoair.flights.core;

import be.kdg.cargoair.flights.domain.FlightPolicy;
import be.kdg.cargoair.flights.port.in.UpdateFlightPolicyCommand;
import be.kdg.cargoair.flights.port.in.UpdateFlightPolicyUseCase;
import be.kdg.cargoair.flights.port.out.FlightPolicyUpdatePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Period;

@Slf4j
@Service
@RequiredArgsConstructor
class DefaultUpdateFlightPolicyUseCase implements UpdateFlightPolicyUseCase {

    private final FlightPolicyUpdatePort flightPolicyUpdatePort;

    @Override
    @Transactional
    public FlightPolicy updateFlightPolicy(UpdateFlightPolicyCommand command) {
        FlightPolicy policy = new FlightPolicy(Duration.ofMinutes(command.actualTimeToleranceMinutes()),
                Period.ofDays(command.retentionDays()));

        flightPolicyUpdatePort.update(policy);
        log.info("Flight policy changed: tolerance {} min, retention {} days", policy.actualTimeTolerance().toMinutes(),
                policy.retention().getDays());
        return policy;
    }
}
