package be.kdg.cargoair.flights.domain.exceptions;

import be.kdg.cargoair.common.exceptions.NotFoundException;

public class DelayNotFoundException extends NotFoundException {

    public DelayNotFoundException(String message) {
        super(message);
    }
}
