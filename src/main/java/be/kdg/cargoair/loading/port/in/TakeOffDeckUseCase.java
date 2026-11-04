package be.kdg.cargoair.loading.port.in;

import be.kdg.cargoair.loading.domain.Flight;
import be.kdg.cargoair.loading.domain.FlightId;
import be.kdg.cargoair.loading.domain.UldCode;

public interface TakeOffDeckUseCase {

    Flight takeOffDeck(FlightId flightId, UldCode code);
}
