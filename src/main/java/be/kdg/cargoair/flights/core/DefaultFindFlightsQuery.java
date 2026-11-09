package be.kdg.cargoair.flights.core;

import be.kdg.cargoair.flights.domain.Flight;
import be.kdg.cargoair.flights.port.in.FindFlightsQuery;
import be.kdg.cargoair.flights.port.in.FlightFilter;
import be.kdg.cargoair.flights.port.out.FlightLoadPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
class DefaultFindFlightsQuery implements FindFlightsQuery {

    // the planners search by the day in Brussels, the date in the FlightKey stays the UTC date
    private static final ZoneId OPERATIONS_ZONE = ZoneId.of("Europe/Brussels");

    private final FlightLoadPort flightLoadPort;
    private final Clock clock;

    // a day only has a few flights, so the other filters are checked in Java
    @Override
    @Transactional(readOnly = true)
    public List<Flight> findFlights(FlightFilter filter) {
        LocalDate date = filter.date() != null ? filter.date() : LocalDate.now(clock.withZone(OPERATIONS_ZONE));
        Instant dayStart = date.atStartOfDay(OPERATIONS_ZONE).toInstant();
        Instant nextDayStart = date.plusDays(1).atStartOfDay(OPERATIONS_ZONE).toInstant();

        List<Flight> flights = new ArrayList<>();
        for (Flight flight : flightLoadPort.loadScheduledBetween(dayStart, nextDayStart)) {
            if (filter.matches(flight)) {
                flights.add(flight);
            }
        }
        return flights;
    }
}
