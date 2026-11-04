package be.kdg.cargoair.loading.domain.exceptions;

import be.kdg.cargoair.common.exceptions.NotFoundException;

public class UldNotFoundException extends NotFoundException {

    public UldNotFoundException(String message) {
        super(message);
    }
}
