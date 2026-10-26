package be.kdg.cargoair.flights.domain.exceptions;

import be.kdg.cargoair.common.exceptions.BusinessRuleException;

public class DelayRequiredException extends BusinessRuleException {

    public DelayRequiredException(String message) {
        super(message);
    }
}
