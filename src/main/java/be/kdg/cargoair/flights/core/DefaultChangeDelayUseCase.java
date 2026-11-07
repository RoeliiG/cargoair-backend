package be.kdg.cargoair.flights.core;

import be.kdg.cargoair.flights.domain.Flight;
import be.kdg.cargoair.flights.domain.exceptions.FlightNotFoundException;
import be.kdg.cargoair.flights.port.in.ChangeDelayCommand;
import be.kdg.cargoair.flights.port.in.ChangeDelayUseCase;
import be.kdg.cargoair.flights.port.out.FlightLoadPort;
import be.kdg.cargoair.flights.port.out.FlightUpdatePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
class DefaultChangeDelayUseCase implements ChangeDelayUseCase {

    private final FlightLoadPort flightLoadPort;
    private final List<FlightUpdatePort> flightUpdatePorts;

    @Override
    @Transactional
    public Flight changeDelay(ChangeDelayCommand command) {
        Flight flight = flightLoadPort.loadById(command.flightId())
                .orElseThrow(() -> new FlightNotFoundException("Flight " + command.flightId().uuid() + " not found"));

        flight.changeDelay(command.delayId(), command.minutes(), command.description());

        flightUpdatePorts.forEach(port -> port.update(flight));
        log.info("Changed delay {} on flight {} to {} min, ETD {} ETA {}", command.delayId().uuid(), flight.getKey(),
                command.minutes(), flight.estimatedDeparture(), flight.estimatedArrival());
        return flight;
    }
}
