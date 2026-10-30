package be.kdg.cargoair.flights.port.in;

import be.kdg.cargoair.flights.domain.Flight;

public interface RemoveDelayUseCase {

    Flight removeDelay(RemoveDelayCommand command);
}
