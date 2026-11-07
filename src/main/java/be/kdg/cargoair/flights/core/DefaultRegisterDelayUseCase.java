package be.kdg.cargoair.flights.core;

import be.kdg.cargoair.flights.domain.Flight;
import be.kdg.cargoair.flights.domain.exceptions.FlightNotFoundException;
import be.kdg.cargoair.flights.port.in.RegisterDelayCommand;
import be.kdg.cargoair.flights.port.in.RegisterDelayUseCase;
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
class DefaultRegisterDelayUseCase implements RegisterDelayUseCase {

    private final FlightLoadPort flightLoadPort;
    private final List<FlightUpdatePort> flightUpdatePorts;

    @Override
    @Transactional
    public Flight registerDelay(RegisterDelayCommand command) {
        Flight flight = flightLoadPort.loadById(command.flightId())
                .orElseThrow(() -> new FlightNotFoundException("Flight " + command.flightId().uuid() + " not found"));

        flight.registerDelay(command.kind(), command.minutes(), command.code(), command.description());

        flightUpdatePorts.forEach(port -> port.update(flight));
        log.info("Registered {} delay of {} min ({}) on flight {}, ETD {} ETA {}", command.kind(), command.minutes(),
                command.code(), flight.getKey(), flight.estimatedDeparture(), flight.estimatedArrival());
        return flight;
    }
}
