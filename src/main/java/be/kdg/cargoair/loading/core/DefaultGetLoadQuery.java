package be.kdg.cargoair.loading.core;

import be.kdg.cargoair.loading.domain.Flight;
import be.kdg.cargoair.loading.domain.FlightId;
import be.kdg.cargoair.loading.domain.exceptions.FlightNotKnownException;
import be.kdg.cargoair.loading.port.in.GetLoadQuery;
import be.kdg.cargoair.loading.port.out.LoadingFlightLoadPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
class DefaultGetLoadQuery implements GetLoadQuery {

    private final LoadingFlightLoadPort loadingFlightLoadPort;

    @Override
    @Transactional(readOnly = true)
    public Flight getLoad(FlightId flightId) {
        return loadingFlightLoadPort.loadById(flightId)
                .orElseThrow(() -> new FlightNotKnownException("Flight " + flightId.uuid() + " not known"));
    }
}
