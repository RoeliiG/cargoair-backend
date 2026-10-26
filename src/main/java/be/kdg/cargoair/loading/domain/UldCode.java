package be.kdg.cargoair.loading.domain;

// three letters for the type, a serial number and the owner's code, e.g. AKE16689R7
public record UldCode(String code) {

    public UldCode {
        if (code == null || !code.matches("^[A-Z]{3}\\d{4,5}[A-Z0-9]{2}$")) {
            throw new IllegalArgumentException("Invalid ULD code: " + code);
        }
    }
}
