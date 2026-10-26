package be.kdg.cargoair.loading.domain.checks;

// a failing hard check blocks the final load, a soft check only warns
public enum CheckKind {
    HARD,
    SOFT
}
