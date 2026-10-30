package be.kdg.cargoair.flights.core;

import be.kdg.cargoair.flights.domain.Flight;
import be.kdg.cargoair.flights.domain.exceptions.FlightNotFoundException;
import be.kdg.cargoair.flights.port.in.RemoveDelayCommand;
import be.kdg.cargoair.flights.port.in.RemoveDelayUseCase;
import be.kdg.cargoair.flights.port.out.FlightLoadPort;
import be.kdg.cargoair.flights.port.out.FlightUpdatePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
class DefaultRemoveDelayUseCase implements RemoveDelayUseCase {

    private final FlightLoadPort flightLoadPort;
    private final List<FlightUpdatePort> flightUpdatePorts;

    @Override
    @Transactional
    public Flight removeDelay(RemoveDelayCommand command) {
        Flight flight = flightLoadPort.loadById(command.flightId())
                .orElseThrow(() -> new FlightNotFoundException("Flight " + command.flightId().uuid() + " not found"));

        flight.removeDelay(command.delayId());

        flightUpdatePorts.forEach(port -> port.update(flight));
        return flight;
    }
}
