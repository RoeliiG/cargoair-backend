package be.kdg.cargoair.loading.domain.exceptions;

import be.kdg.cargoair.common.exceptions.BusinessRuleException;

// the position is not on the floor plan or another uld is already there
public class PositionNotAvailableException extends BusinessRuleException {

    public PositionNotAvailableException(String message) {
        super(message);
    }
}
