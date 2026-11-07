package be.kdg.cargoair.flights.core;

import be.kdg.cargoair.flights.domain.Flight;
import be.kdg.cargoair.flights.port.in.ReceiveFinalLoadCommand;
import be.kdg.cargoair.flights.port.in.ReceiveFinalLoadUseCase;
import be.kdg.cargoair.flights.port.out.FlightLoadPort;
import be.kdg.cargoair.flights.port.out.FlightUpdatePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
class DefaultReceiveFinalLoadUseCase implements ReceiveFinalLoadUseCase {

    private final FlightLoadPort flightLoadPort;
    private final List<FlightUpdatePort> flightUpdatePorts;

    @Override
    @Transactional
    public void receiveFinalLoad(ReceiveFinalLoadCommand command) {
        Optional<Flight> found = flightLoadPort.loadById(command.flightId());
        // the flight can already be removed by the retention job, retrying would not bring it back
        if (found.isEmpty()) {
            log.warn("CPM {} is for unknown flight {}", command.messageId(), command.flightId().uuid());
            return;
        }

        Flight flight = found.get();
        if (!flight.receiveFinalLoad()) {
            log.info("Skipped CPM {}: the final load of flight {} was already received", command.messageId(),
                    flight.getKey());
            return;
        }
        flightUpdatePorts.forEach(port -> port.update(flight));
        log.info("Received the final load (CPM {}) of flight {}", command.messageId(), flight.getKey());
    }
}
