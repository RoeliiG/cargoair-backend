package be.kdg.cargoair.loading.adapter.out.persistence;

import be.kdg.cargoair.loading.domain.LoadPolicy;
import be.kdg.cargoair.loading.port.out.LoadPolicyLoadPort;
import be.kdg.cargoair.loading.port.out.LoadPolicyUpdatePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@RequiredArgsConstructor
class LoadPolicyPersistenceAdapter implements LoadPolicyLoadPort, LoadPolicyUpdatePort {

    private final LoadPolicyJpaRepository repository;

    @Override
    public LoadPolicy load() {
        LoadPolicyJpaEntity entity = repository.findById(LoadPolicyJpaEntity.ID)
                .orElseThrow(() -> new IllegalStateException("The load policy row is missing in the database"));
        return new LoadPolicy(Duration.ofMinutes(entity.getWindowOpeningMinutes()),
                Duration.ofMinutes(entity.getWindowClosingMinutes()),
                entity.getMaxLateralDifferencePercent(),
                entity.getOffloadingKind());
    }

    @Override
    public void update(LoadPolicy policy) {
        repository.save(new LoadPolicyJpaEntity((int) policy.windowOpening().toMinutes(),
                (int) policy.windowClosing().toMinutes(), policy.maxLateralDifferencePercent(),
                policy.offloadingKind()));
    }
}
