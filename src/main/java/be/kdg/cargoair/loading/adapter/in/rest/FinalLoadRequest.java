package be.kdg.cargoair.loading.adapter.in.rest;

import java.util.List;

// the names of the soft warnings the planner confirms, e.g. "Not all cargo loaded"
public record FinalLoadRequest(List<String> confirmedWarnings) {
}
