package be.kdg.cargoair.flights.core;

import be.kdg.cargoair.flights.domain.Flight;
import be.kdg.cargoair.flights.port.in.FindFlightsQuery;
import be.kdg.cargoair.flights.port.in.FlightFilter;
import be.kdg.cargoair.flights.port.out.FlightLoadPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
class DefaultFindFlightsQuery implements FindFlightsQuery {

    private final FlightLoadPort flightLoadPort;
    private final Clock clock;

    // a day only has a few flights, so the other filters are checked in Java
    @Override
    @Transactional(readOnly = true)
    public List<Flight> findFlights(FlightFilter filter) {
        LocalDate date = filter.date() != null ? filter.date() : LocalDate.now(clock);

        List<Flight> flights = new ArrayList<>();
        for (Flight flight : flightLoadPort.loadByDate(date)) {
            if (filter.matches(flight)) {
                flights.add(flight);
            }
        }
        return flights;
    }
}
