package be.kdg.cargoair.loading.domain.exceptions;

import be.kdg.cargoair.common.exceptions.BusinessRuleException;

// a hard check fails or a soft warning was not confirmed
public class FinalLoadRefusedException extends BusinessRuleException {

    public FinalLoadRefusedException(String message) {
        super(message);
    }
}
