package be.kdg.cargoair.common.exceptions;

// an action that the rules of the domain do not allow
public abstract class BusinessRuleException extends RuntimeException {

    protected BusinessRuleException(String message) {
        super(message);
    }
}
