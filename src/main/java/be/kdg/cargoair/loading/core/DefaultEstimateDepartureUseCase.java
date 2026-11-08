package be.kdg.cargoair.loading.core;

import be.kdg.cargoair.loading.domain.Flight;
import be.kdg.cargoair.loading.domain.exceptions.FlightNotKnownException;
import be.kdg.cargoair.loading.port.in.EstimateDepartureCommand;
import be.kdg.cargoair.loading.port.in.EstimateDepartureUseCase;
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
class DefaultEstimateDepartureUseCase implements EstimateDepartureUseCase {

    private final LoadingFlightLoadPort loadingFlightLoadPort;
    private final List<LoadingFlightUpdatePort> loadingFlightUpdatePorts;

    @Override
    @Transactional
    public void estimateDeparture(EstimateDepartureCommand command) {
        Flight flight = loadingFlightLoadPort.loadById(command.flightId())
                .orElseThrow(() -> {
                    log.warn("ETD {} is for unknown flight {}, it is retried and then set aside",
                            command.messageId(), command.flightId().uuid());
                    return new FlightNotKnownException("Flight " + command.flightId().uuid() + " not known");
                });

        if (!flight.estimateDeparture(command.etd(), command.sequence())) {
            log.info("Skipped ETD {}: sequence {} is not newer than {} for flight {}", command.messageId(),
                    command.sequence(), flight.getLastAppliedSequence(), flight.getKey());
            return;
        }
        loadingFlightUpdatePorts.forEach(port -> port.update(flight));
        log.info("Applied ETD {} (sequence {}) to flight {}", command.etd(), command.sequence(), flight.getKey());
    }
}
