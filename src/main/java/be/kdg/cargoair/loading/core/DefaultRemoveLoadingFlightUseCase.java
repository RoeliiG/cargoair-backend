package be.kdg.cargoair.loading.core;

import be.kdg.cargoair.loading.domain.Flight;
import be.kdg.cargoair.loading.port.in.FlightMessageCommand;
import be.kdg.cargoair.loading.port.in.RemoveLoadingFlightUseCase;
import be.kdg.cargoair.loading.port.out.LoadingFlightLoadPort;
import be.kdg.cargoair.loading.port.out.LoadingFlightUpdatePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
class DefaultRemoveLoadingFlightUseCase implements RemoveLoadingFlightUseCase {

    private final LoadingFlightLoadPort loadingFlightLoadPort;
    private final List<LoadingFlightUpdatePort> loadingFlightUpdatePorts;

    @Override
    @Transactional
    public void removeFlight(FlightMessageCommand command) {
        Optional<Flight> found = loadingFlightLoadPort.loadById(command.flightId());
        // already gone, so this is a duplicate and retrying would not change anything
        if (found.isEmpty()) {
            log.info("Skipped removal {}: flight {} is not known", command.messageId(), command.flightId().uuid());
            return;
        }
        loadingFlightUpdatePorts.forEach(port -> port.delete(found.get()));
        log.info("Removed flight {} from load planning", found.get().getKey());
    }
}
