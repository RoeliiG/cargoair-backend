package be.kdg.cargoair.loading.core;

import be.kdg.cargoair.loading.domain.LoadPolicy;
import be.kdg.cargoair.loading.port.in.UpdateLoadPolicyCommand;
import be.kdg.cargoair.loading.port.in.UpdateLoadPolicyUseCase;
import be.kdg.cargoair.loading.port.out.LoadPolicyUpdatePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;

@Service
@RequiredArgsConstructor
class DefaultUpdateLoadPolicyUseCase implements UpdateLoadPolicyUseCase {

    private final LoadPolicyUpdatePort loadPolicyUpdatePort;

    @Override
    @Transactional
    public LoadPolicy updateLoadPolicy(UpdateLoadPolicyCommand command) {
        LoadPolicy policy = new LoadPolicy(Duration.ofMinutes(command.windowOpeningMinutes()),
                Duration.ofMinutes(command.windowClosingMinutes()), command.maxLateralDifferencePercent(),
                command.offloadingKind());

        loadPolicyUpdatePort.update(policy);
        return policy;
    }
}
