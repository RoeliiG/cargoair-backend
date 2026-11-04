package be.kdg.cargoair.loading.port.in;

import be.kdg.cargoair.loading.domain.Flight;
import be.kdg.cargoair.loading.domain.FlightId;

// refused outside the loading window
public interface CheckLoadQuery {

    Flight checkLoad(FlightId flightId);
}
