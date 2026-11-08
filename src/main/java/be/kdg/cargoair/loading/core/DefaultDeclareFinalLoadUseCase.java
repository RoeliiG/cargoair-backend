package be.kdg.cargoair.loading.core;

import be.kdg.cargoair.loading.domain.Flight;
import be.kdg.cargoair.loading.domain.exceptions.FlightNotKnownException;
import be.kdg.cargoair.loading.port.in.DeclareFinalLoadCommand;
import be.kdg.cargoair.loading.port.in.DeclareFinalLoadUseCase;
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
class DefaultDeclareFinalLoadUseCase implements DeclareFinalLoadUseCase {

    private final LoadingFlightLoadPort loadingFlightLoadPort;
    private final List<LoadingFlightUpdatePort> loadingFlightUpdatePorts;
    private final LoadPolicyLoadPort loadPolicyLoadPort;
    private final Clock clock;

    @Override
    @Transactional
    public Flight declareFinalLoad(DeclareFinalLoadCommand command) {
        Flight flight = loadingFlightLoadPort.loadById(command.flightId())
                .orElseThrow(() -> new FlightNotKnownException("Flight " + command.flightId().uuid() + " not known"));

        // the policy is read again here, so the checks use the current settings
        flight.declareFinal(command.confirmedWarnings(), Instant.now(clock), loadPolicyLoadPort.load());

        loadingFlightUpdatePorts.forEach(port -> port.update(flight));
        log.info("Declared the load of flight {} final with {} ULDs, confirmed warnings {}", flight.getKey(),
                flight.getUlds().size(), command.confirmedWarnings());
        return flight;
    }
}
