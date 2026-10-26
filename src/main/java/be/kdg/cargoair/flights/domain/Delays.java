package be.kdg.cargoair.flights.domain;

import be.kdg.cargoair.flights.domain.exceptions.DelayNotFoundException;

import java.util.ArrayList;
import java.util.List;

// the delays of one departure or one arrival, used by both so the list logic is written once
class Delays {

    private final List<Delay> delays;

    Delays(List<Delay> delays) {
        if (delays == null) {
            throw new IllegalArgumentException("Delays must not be null");
        }
        this.delays = new ArrayList<>(delays);
    }

    // the estimate is never stored: it is always the sum of what is registered now
    int totalMinutes() {
        int total = 0;
        for (Delay delay : delays) {
            total += delay.getMinutes();
        }
        return total;
    }

    boolean contains(DelayId id) {
        for (Delay delay : delays) {
            if (delay.getId().equals(id)) {
                return true;
            }
        }
        return false;
    }

    void add(Delay delay) {
        delays.add(delay);
    }

    void correct(DelayId id, int minutes, String description) {
        find(id).correct(minutes, description);
    }

    void remove(DelayId id) {
        delays.remove(find(id));
    }

    List<Delay> asList() {
        return List.copyOf(delays);
    }

    private Delay find(DelayId id) {
        for (Delay delay : delays) {
            if (delay.getId().equals(id)) {
                return delay;
            }
        }
        throw new DelayNotFoundException("Delay " + id.uuid() + " not found");
    }
}
