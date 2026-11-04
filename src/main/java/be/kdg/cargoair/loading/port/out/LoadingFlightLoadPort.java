package be.kdg.cargoair.loading.port.out;

import be.kdg.cargoair.common.FlightKey;
import be.kdg.cargoair.loading.domain.Flight;
import be.kdg.cargoair.loading.domain.FlightId;

import java.util.Optional;

public interface LoadingFlightLoadPort {

    Optional<Flight> loadById(FlightId id);

    // bookings only know the flight number, the date and the departure airport
    Optional<Flight> loadByKey(FlightKey key);
}
