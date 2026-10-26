package be.kdg.cargoair.loading.domain.deck;

// a place on the deck, e.g. A1, CL or X; which positions exist is up to the floor plan
public record Position(String code) {

    public Position {
        if (code == null || !code.matches("^[A-Z][A-Z0-9]?$")) {
            throw new IllegalArgumentException("Invalid position: " + code);
        }
    }
}
