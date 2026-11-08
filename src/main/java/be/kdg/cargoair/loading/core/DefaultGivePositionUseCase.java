package be.kdg.cargoair.loading.core;

import be.kdg.cargoair.loading.domain.Flight;
import be.kdg.cargoair.loading.domain.exceptions.FlightNotKnownException;
import be.kdg.cargoair.loading.port.in.GivePositionCommand;
import be.kdg.cargoair.loading.port.in.GivePositionUseCase;
import be.kdg.cargoair.loading.port.out.LoadPolicyLoadPort;
import be.kdg.cargoair.loading.port.out.LoadingFlightLoadPort;
import be.kdg.cargoair.loading.port.out.LoadingFlightUpdatePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
class DefaultGivePositionUseCase implements GivePositionUseCase {

    private final LoadingFlightLoadPort loadingFlightLoadPort;
    private final List<LoadingFlightUpdatePort> loadingFlightUpdatePorts;
    private final LoadPolicyLoadPort loadPolicyLoadPort;
    private final Clock clock;

    @Override
    @Transactional
    public Flight givePosition(GivePositionCommand command) {
        Flight flight = loadingFlightLoadPort.loadById(command.flightId())
                .orElseThrow(() -> new FlightNotKnownException("Flight " + command.flightId().uuid() + " not known"));

        flight.givePosition(command.code(), command.position(), Instant.now(clock), loadPolicyLoadPort.load());

        loadingFlightUpdatePorts.forEach(port -> port.update(flight));
        log.info("Gave ULD {} position {} on flight {}", command.code().code(), command.position().code(),
                flight.getKey());
        return flight;
    }
}
