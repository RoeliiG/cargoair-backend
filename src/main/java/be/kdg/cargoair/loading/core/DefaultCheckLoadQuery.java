package be.kdg.cargoair.loading.core;

import be.kdg.cargoair.loading.domain.Flight;
import be.kdg.cargoair.loading.domain.FlightId;
import be.kdg.cargoair.loading.domain.exceptions.FlightNotKnownException;
import be.kdg.cargoair.loading.port.in.CheckLoadQuery;
import be.kdg.cargoair.loading.port.out.LoadPolicyLoadPort;
import be.kdg.cargoair.loading.port.out.LoadingFlightLoadPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

@Service
@RequiredArgsConstructor
class DefaultCheckLoadQuery implements CheckLoadQuery {

    private final LoadingFlightLoadPort loadingFlightLoadPort;
    private final LoadPolicyLoadPort loadPolicyLoadPort;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public Flight checkLoad(FlightId flightId) {
        Flight flight = loadingFlightLoadPort.loadById(flightId)
                .orElseThrow(() -> new FlightNotKnownException("Flight " + flightId.uuid() + " not known"));

        // throws outside the window, the view builds the report itself
        flight.check(Instant.now(clock), loadPolicyLoadPort.load());
        return flight;
    }
}
