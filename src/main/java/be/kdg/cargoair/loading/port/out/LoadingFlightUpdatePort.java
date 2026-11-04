package be.kdg.cargoair.loading.port.out;

import be.kdg.cargoair.loading.domain.Flight;

public interface LoadingFlightUpdatePort {

    void update(Flight flight);

    void delete(Flight flight);
}
