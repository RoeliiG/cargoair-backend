package be.kdg.cargoair.common;

public record Airport(String code) {

    public Airport {
        if (code == null || !code.matches("^[A-Z]{3}$")) {
            throw new IllegalArgumentException("Airport code must be three capital letters, got " + code);
        }
    }
}
