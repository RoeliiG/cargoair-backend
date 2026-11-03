package be.kdg.cargoair.loading.domain.checks;

// reason is empty when the check passed
public record CheckResult(String name, CheckKind kind, boolean passed, String reason) {

    public static CheckResult pass(String name, CheckKind kind) {
        return new CheckResult(name, kind, true, "");
    }

    public static CheckResult fail(String name, CheckKind kind, String reason) {
        return new CheckResult(name, kind, false, reason);
    }
}
