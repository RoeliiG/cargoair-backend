package be.kdg.cargoair.flights.core;

import be.kdg.cargoair.flights.domain.Flight;
import be.kdg.cargoair.flights.domain.FlightId;
import be.kdg.cargoair.flights.domain.exceptions.FlightNotFoundException;
import be.kdg.cargoair.flights.port.in.RemoveFlightUseCase;
import be.kdg.cargoair.flights.port.out.FlightLoadPort;
import be.kdg.cargoair.flights.port.out.FlightUpdatePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
class DefaultRemoveFlightUseCase implements RemoveFlightUseCase {

    private final FlightLoadPort flightLoadPort;
    private final List<FlightUpdatePort> flightUpdatePorts;

    // one flight per transaction, the retention job calls this for every expired flight
    @Override
    @Transactional
    public void removeFlight(FlightId flightId) {
        Flight flight = flightLoadPort.loadById(flightId)
                .orElseThrow(() -> new FlightNotFoundException("Flight " + flightId.uuid() + " not found"));

        flight.remove();

        flightUpdatePorts.forEach(port -> port.delete(flight));
    }
}
