package be.kdg.cargoair.flights.domain.exceptions;

import be.kdg.cargoair.common.exceptions.BusinessRuleException;

// the action does not fit the state of the flight (scheduled, departed, landed)
public class FlightStateException extends BusinessRuleException {

    public FlightStateException(String message) {
        super(message);
    }
}
