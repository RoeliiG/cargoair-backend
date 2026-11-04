package be.kdg.cargoair.flights.adapter.in.scheduling;

import be.kdg.cargoair.flights.domain.Flight;
import be.kdg.cargoair.flights.port.in.FindExpiredFlightsQuery;
import be.kdg.cargoair.flights.port.in.RemoveFlightUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

// also runs right after startup, so flights that expired while the application was down are removed too
@Slf4j
@Component
@RequiredArgsConstructor
class FlightRetentionJob {

    private final FindExpiredFlightsQuery findExpiredFlightsQuery;
    private final RemoveFlightUseCase removeFlightUseCase;

    @Scheduled(fixedDelay = 1, timeUnit = TimeUnit.HOURS)
    void removeExpiredFlights() {
        for (Flight flight : findExpiredFlightsQuery.findExpiredFlights()) {
            removeFlightUseCase.removeFlight(flight.getId());
            log.info("Removed flight {}: its retention period is over", flight.getKey());
        }
    }
}
