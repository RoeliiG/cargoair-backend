package be.kdg.cargoair.flights.port.in;

import be.kdg.cargoair.flights.domain.Flight;

public interface RecordActualDepartureUseCase {

    Flight recordActualDeparture(RecordActualTimeCommand command);
}
