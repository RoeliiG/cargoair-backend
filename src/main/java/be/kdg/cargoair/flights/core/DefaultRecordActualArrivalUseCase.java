package be.kdg.cargoair.flights.core;

import be.kdg.cargoair.flights.domain.Flight;
import be.kdg.cargoair.flights.domain.exceptions.FlightNotFoundException;
import be.kdg.cargoair.flights.port.in.RecordActualArrivalUseCase;
import be.kdg.cargoair.flights.port.in.RecordActualTimeCommand;
import be.kdg.cargoair.flights.port.out.FlightLoadPort;
import be.kdg.cargoair.flights.port.out.FlightPolicyLoadPort;
import be.kdg.cargoair.flights.port.out.FlightUpdatePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
class DefaultRecordActualArrivalUseCase implements RecordActualArrivalUseCase {

    private final FlightLoadPort flightLoadPort;
    private final List<FlightUpdatePort> flightUpdatePorts;
    private final FlightPolicyLoadPort flightPolicyLoadPort;
    private final Clock clock;

    @Override
    @Transactional
    public Flight recordActualArrival(RecordActualTimeCommand command) {
        Flight flight = flightLoadPort.loadById(command.flightId())
                .orElseThrow(() -> new FlightNotFoundException("Flight " + command.flightId().uuid() + " not found"));

        flight.recordActualArrival(command.time(), Instant.now(clock), flightPolicyLoadPort.load());

        flightUpdatePorts.forEach(port -> port.update(flight));
        return flight;
    }
}
