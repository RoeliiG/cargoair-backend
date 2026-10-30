package be.kdg.cargoair.flights.core;

import be.kdg.cargoair.flights.domain.Flight;
import be.kdg.cargoair.flights.domain.FlightId;
import be.kdg.cargoair.flights.domain.exceptions.FlightNotFoundException;
import be.kdg.cargoair.flights.port.in.GetFlightQuery;
import be.kdg.cargoair.flights.port.out.FlightLoadPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
class DefaultGetFlightQuery implements GetFlightQuery {

    private final FlightLoadPort flightLoadPort;

    @Override
    @Transactional(readOnly = true)
    public Flight getFlight(FlightId flightId) {
        return flightLoadPort.loadById(flightId)
                .orElseThrow(() -> new FlightNotFoundException("Flight " + flightId.uuid() + " not found"));
    }
}
