package be.kdg.cargoair.loading.core;

import be.kdg.cargoair.loading.domain.LoadPolicy;
import be.kdg.cargoair.loading.port.in.UpdateLoadPolicyCommand;
import be.kdg.cargoair.loading.port.in.UpdateLoadPolicyUseCase;
import be.kdg.cargoair.loading.port.out.LoadPolicyUpdatePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;

@Slf4j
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
        log.info("Load policy changed: window opens {} min before STD, closes {} min before ETD, "
                + "max lateral difference {}%, offloading {}", command.windowOpeningMinutes(),
                command.windowClosingMinutes(), command.maxLateralDifferencePercent(), command.offloadingKind());
        return policy;
    }
}
