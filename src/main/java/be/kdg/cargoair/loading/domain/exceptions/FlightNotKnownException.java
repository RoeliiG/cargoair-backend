package be.kdg.cargoair.loading.domain.exceptions;

import be.kdg.cargoair.common.exceptions.NotFoundException;

// load planning has no copy of this flight (yet), a message for it is retried
public class FlightNotKnownException extends NotFoundException {

    public FlightNotKnownException(String message) {
        super(message);
    }
}
