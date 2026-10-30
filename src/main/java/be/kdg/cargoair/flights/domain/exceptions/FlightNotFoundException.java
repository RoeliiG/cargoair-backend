package be.kdg.cargoair.flights.domain.exceptions;

import be.kdg.cargoair.common.exceptions.NotFoundException;

public class FlightNotFoundException extends NotFoundException {

    public FlightNotFoundException(String message) {
        super(message);
    }
}
