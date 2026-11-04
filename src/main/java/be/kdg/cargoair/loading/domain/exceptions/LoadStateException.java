package be.kdg.cargoair.loading.domain.exceptions;

import be.kdg.cargoair.common.exceptions.BusinessRuleException;

// the load cannot change now: window closed, load final or flight departed
public class LoadStateException extends BusinessRuleException {

    public LoadStateException(String message) {
        super(message);
    }
}
