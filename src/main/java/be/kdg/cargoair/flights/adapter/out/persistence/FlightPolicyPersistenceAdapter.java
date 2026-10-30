package be.kdg.cargoair.flights.adapter.out.persistence;

import be.kdg.cargoair.flights.domain.FlightPolicy;
import be.kdg.cargoair.flights.port.out.FlightPolicyLoadPort;
import be.kdg.cargoair.flights.port.out.FlightPolicyUpdatePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Period;

@Component
@RequiredArgsConstructor
class FlightPolicyPersistenceAdapter implements FlightPolicyLoadPort, FlightPolicyUpdatePort {

    private final FlightPolicyJpaRepository repository;

    @Override
    public FlightPolicy load() {
        FlightPolicyJpaEntity entity = repository.findById(FlightPolicyJpaEntity.ID)
                .orElseThrow(() -> new IllegalStateException("The flight policy row is missing in the database"));
        return new FlightPolicy(Duration.ofMinutes(entity.getActualTimeToleranceMinutes()),
                Period.ofDays(entity.getRetentionDays()));
    }

    @Override
    public void update(FlightPolicy policy) {
        repository.save(new FlightPolicyJpaEntity((int) policy.actualTimeTolerance().toMinutes(),
                policy.retention().getDays()));
    }
}
