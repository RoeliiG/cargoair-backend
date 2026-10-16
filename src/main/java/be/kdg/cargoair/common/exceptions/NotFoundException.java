package be.kdg.cargoair.common.exceptions;

// something that was asked for does not exist
public abstract class NotFoundException extends RuntimeException {

    protected NotFoundException(String message) {
        super(message);
    }
}
