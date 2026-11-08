package be.kdg.cargoair.loading.core;

import be.kdg.cargoair.loading.domain.Flight;
import be.kdg.cargoair.loading.domain.FlightId;
import be.kdg.cargoair.loading.domain.UldCode;
import be.kdg.cargoair.loading.domain.exceptions.FlightNotKnownException;
import be.kdg.cargoair.loading.port.in.TakeOffDeckUseCase;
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
class DefaultTakeOffDeckUseCase implements TakeOffDeckUseCase {

    private final LoadingFlightLoadPort loadingFlightLoadPort;
    private final List<LoadingFlightUpdatePort> loadingFlightUpdatePorts;
    private final LoadPolicyLoadPort loadPolicyLoadPort;
    private final Clock clock;

    @Override
    @Transactional
    public Flight takeOffDeck(FlightId flightId, UldCode code) {
        Flight flight = loadingFlightLoadPort.loadById(flightId)
                .orElseThrow(() -> new FlightNotKnownException("Flight " + flightId.uuid() + " not known"));

        flight.takeOffDeck(code, Instant.now(clock), loadPolicyLoadPort.load());

        loadingFlightUpdatePorts.forEach(port -> port.update(flight));
        log.info("Took ULD {} off the deck of flight {}", code.code(), flight.getKey());
        return flight;
    }
}
