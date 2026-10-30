package be.kdg.cargoair.flights.domain;

import lombok.Getter;

// a delay on the departure or on the arrival, the planner can correct or remove it later
@Getter
public class Delay {

    // a flight held up longer than 12 hours is re-scheduled, not delayed
    public static final int MAX_MINUTES = 720;

    private final DelayId id;
    private final DelayKind kind;
    private final DelayCode code;
    private int minutes;
    private String description;

    private Delay(DelayId id, DelayKind kind, DelayCode code, int minutes, String description) {
        if (id == null || kind == null || code == null) {
            throw new IllegalArgumentException("Delay id, kind and code must not be null");
        }
        checkMinutes(minutes);
        checkDescription(description);
        this.id = id;
        this.kind = kind;
        this.code = code;
        this.minutes = minutes;
        this.description = description;
    }

    public static Delay register(DelayKind kind, DelayCode code, int minutes, String description) {
        return new Delay(DelayId.create(), kind, code, minutes, description);
    }

    public static Delay restore(DelayId id, DelayKind kind, DelayCode code, int minutes, String description) {
        return new Delay(id, kind, code, minutes, description);
    }

    // kind and code stay, only the minutes and the description can be corrected
    void correct(int minutes, String description) {
        checkMinutes(minutes);
        checkDescription(description);
        this.minutes = minutes;
        this.description = description;
    }

    private static void checkMinutes(int minutes) {
        if (minutes < 1 || minutes > MAX_MINUTES) {
            throw new IllegalArgumentException("Delay must be between 1 and " + MAX_MINUTES + " minutes, got " + minutes);
        }
    }

    private static void checkDescription(String description) {
        // the column is VARCHAR(255)
        if (description == null || description.isBlank() || description.length() > 255) {
            throw new IllegalArgumentException("Delay description must be 1 to 255 characters");
        }
    }
}
