package be.kdg.cargoair.flights.port.out;

import be.kdg.cargoair.common.FlightKey;
import be.kdg.cargoair.flights.domain.Flight;
import be.kdg.cargoair.flights.domain.FlightId;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface FlightLoadPort {

    Optional<Flight> loadById(FlightId id);

    Optional<Flight> loadByKey(FlightKey key);

    boolean existsByKey(FlightKey key);

    // sorted by STD
    List<Flight> loadByDate(LocalDate scheduledDepartureDate);

    List<Flight> loadScheduledOnOrBefore(LocalDate date);
}
