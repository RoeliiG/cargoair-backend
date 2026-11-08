package be.kdg.cargoair.loading.core;

import be.kdg.cargoair.loading.domain.Flight;
import be.kdg.cargoair.loading.port.in.AnnounceFlightCommand;
import be.kdg.cargoair.loading.port.in.AnnounceFlightUseCase;
import be.kdg.cargoair.loading.port.out.LoadingFlightLoadPort;
import be.kdg.cargoair.loading.port.out.LoadingFlightUpdatePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
class DefaultAnnounceFlightUseCase implements AnnounceFlightUseCase {

    private final LoadingFlightLoadPort loadingFlightLoadPort;
    private final List<LoadingFlightUpdatePort> loadingFlightUpdatePorts;

    @Override
    @Transactional
    public void announceFlight(AnnounceFlightCommand command) {
        if (loadingFlightLoadPort.loadById(command.flightId()).isPresent()) {
            log.info("Skipped FLM {}: flight {} is already known", command.messageId(), command.key());
            return;
        }

        Flight flight = Flight.announce(command.flightId(), command.sequence(), command.key(),
                command.destination(), command.std());

        loadingFlightUpdatePorts.forEach(port -> port.update(flight));
        log.info("Announced flight {} from FLM {}, STD {}", flight.getKey(), command.messageId(), command.std());
    }
}
