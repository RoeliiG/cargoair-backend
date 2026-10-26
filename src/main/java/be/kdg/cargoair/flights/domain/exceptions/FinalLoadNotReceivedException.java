package be.kdg.cargoair.flights.domain.exceptions;

import be.kdg.cargoair.common.exceptions.BusinessRuleException;

// a flight may only depart once load planning declared its load final (CPM)
public class FinalLoadNotReceivedException extends BusinessRuleException {

    public FinalLoadNotReceivedException(String message) {
        super(message);
    }
}
