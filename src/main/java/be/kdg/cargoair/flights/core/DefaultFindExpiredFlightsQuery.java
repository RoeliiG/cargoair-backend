package be.kdg.cargoair.flights.core;

import be.kdg.cargoair.flights.domain.Flight;
import be.kdg.cargoair.flights.port.in.FindExpiredFlightsQuery;
import be.kdg.cargoair.flights.port.out.FlightLoadPort;
import be.kdg.cargoair.flights.port.out.FlightPolicyLoadPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
class DefaultFindExpiredFlightsQuery implements FindExpiredFlightsQuery {

    private final FlightLoadPort flightLoadPort;
    private final FlightPolicyLoadPort flightPolicyLoadPort;
    private final Clock clock;

    // the policy is read every time, so a changed retention counts for the old flights too
    @Override
    @Transactional(readOnly = true)
    public List<Flight> findExpiredFlights() {
        LocalDate cutoff = flightPolicyLoadPort.load().removalCutoff(LocalDate.now(clock));
        return flightLoadPort.loadScheduledOnOrBefore(cutoff);
    }
}
