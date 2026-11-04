package be.kdg.cargoair.loading.port.in;

import be.kdg.cargoair.loading.domain.Flight;
import be.kdg.cargoair.loading.domain.FlightId;

public interface GetLoadQuery {

    Flight getLoad(FlightId flightId);
}
