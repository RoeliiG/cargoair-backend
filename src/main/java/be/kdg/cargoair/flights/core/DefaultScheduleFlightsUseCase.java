package be.kdg.cargoair.flights.core;

import be.kdg.cargoair.common.FlightKey;
import be.kdg.cargoair.flights.domain.Flight;
import be.kdg.cargoair.flights.domain.PlannedFlight;
import be.kdg.cargoair.flights.port.in.ScheduleFlightsCommand;
import be.kdg.cargoair.flights.port.in.ScheduleFlightsUseCase;
import be.kdg.cargoair.flights.port.out.FlightLoadPort;
import be.kdg.cargoair.flights.port.out.FlightPolicyLoadPort;
import be.kdg.cargoair.flights.port.out.FlightUpdatePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
class DefaultScheduleFlightsUseCase implements ScheduleFlightsUseCase {

    private final FlightLoadPort flightLoadPort;
    private final List<FlightUpdatePort> flightUpdatePorts;
    private final FlightPolicyLoadPort flightPolicyLoadPort;
    private final Clock clock;

    // one transaction for the whole schedule message
    @Override
    @Transactional
    public void scheduleFlights(ScheduleFlightsCommand command) {
        LocalDate cutoff = flightPolicyLoadPort.load().removalCutoff(LocalDate.now(clock));

        for (PlannedFlight planned : command.schedule().plannedFlights()) {
            LocalDate date = LocalDate.ofInstant(planned.std(), ZoneOffset.UTC);
            FlightKey key = new FlightKey(planned.flightNumber(), date, planned.departureAirport());

            // the retention job would remove it again within the hour
            if (!date.isAfter(cutoff)) {
                log.info("Skipped flight {} of message {}: its date is already due for removal", key,
                        command.messageId());
                continue;
            }
            // the same schedule can arrive twice, a flight is only created once
            if (flightLoadPort.existsByKey(key)) {
                log.info("Skipped flight {} of message {}: it already exists", key, command.messageId());
                continue;
            }

            Flight flight = Flight.create(planned.flightNumber(), planned.departureAirport(),
                    planned.arrivalAirport(), planned.aircraftRegistration(), planned.std(), planned.sta());
            flightUpdatePorts.forEach(port -> port.update(flight));
            log.info("Created flight {} from message {}", key, command.messageId());
        }
    }
}
