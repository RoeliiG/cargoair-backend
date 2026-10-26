package be.kdg.cargoair.flights.domain.exceptions;

import be.kdg.cargoair.common.exceptions.BusinessRuleException;

// a flight held up longer than 12 hours in total is re-scheduled, not delayed
public class DelayLimitException extends BusinessRuleException {

    public DelayLimitException(String message) {
        super(message);
    }
}
