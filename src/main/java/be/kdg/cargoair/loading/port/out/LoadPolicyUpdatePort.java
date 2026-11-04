package be.kdg.cargoair.loading.port.out;

import be.kdg.cargoair.loading.domain.LoadPolicy;

public interface LoadPolicyUpdatePort {

    void update(LoadPolicy policy);
}
