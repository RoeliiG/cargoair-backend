package be.kdg.cargoair.flights.port.out;

import be.kdg.cargoair.common.FlightKey;
import be.kdg.cargoair.flights.domain.Flight;
import be.kdg.cargoair.flights.domain.FlightId;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface FlightLoadPort {

    Optional<Flight> loadById(FlightId id);

    boolean existsByKey(FlightKey key);

    // from is included, to is not, sorted by STD
    List<Flight> loadScheduledBetween(Instant from, Instant to);

    List<Flight> loadScheduledOnOrBefore(LocalDate date);
}
