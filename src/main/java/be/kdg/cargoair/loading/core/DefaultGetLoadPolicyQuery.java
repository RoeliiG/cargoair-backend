package be.kdg.cargoair.loading.core;

import be.kdg.cargoair.loading.domain.LoadPolicy;
import be.kdg.cargoair.loading.port.in.GetLoadPolicyQuery;
import be.kdg.cargoair.loading.port.out.LoadPolicyLoadPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
class DefaultGetLoadPolicyQuery implements GetLoadPolicyQuery {

    private final LoadPolicyLoadPort loadPolicyLoadPort;

    @Override
    @Transactional(readOnly = true)
    public LoadPolicy getLoadPolicy() {
        return loadPolicyLoadPort.load();
    }
}
