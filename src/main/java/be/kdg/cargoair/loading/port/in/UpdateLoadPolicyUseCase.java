package be.kdg.cargoair.loading.port.in;

import be.kdg.cargoair.loading.domain.LoadPolicy;

public interface UpdateLoadPolicyUseCase {

    LoadPolicy updateLoadPolicy(UpdateLoadPolicyCommand command);
}
