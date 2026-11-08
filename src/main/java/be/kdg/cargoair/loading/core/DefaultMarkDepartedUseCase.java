package be.kdg.cargoair.loading.core;

import be.kdg.cargoair.loading.domain.Flight;
import be.kdg.cargoair.loading.domain.exceptions.FlightNotKnownException;
import be.kdg.cargoair.loading.port.in.FlightMessageCommand;
import be.kdg.cargoair.loading.port.in.MarkDepartedUseCase;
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
class DefaultMarkDepartedUseCase implements MarkDepartedUseCase {

    private final LoadingFlightLoadPort loadingFlightLoadPort;
    private final List<LoadingFlightUpdatePort> loadingFlightUpdatePorts;

    @Override
    @Transactional
    public void markDeparted(FlightMessageCommand command) {
        Flight flight = loadingFlightLoadPort.loadById(command.flightId())
                .orElseThrow(() -> {
                    log.warn("MVT-AD {} is for unknown flight {}, it is retried and then set aside",
                            command.messageId(), command.flightId().uuid());
                    return new FlightNotKnownException("Flight " + command.flightId().uuid() + " not known");
                });

        if (flight.isDeparted()) {
            log.info("Skipped MVT-AD {}: flight {} already departed", command.messageId(), flight.getKey());
            return;
        }
        flight.markDeparted(command.sequence());
        loadingFlightUpdatePorts.forEach(port -> port.update(flight));
        log.info("Flight {} departed, its load is closed", flight.getKey());
    }
}
