package be.kdg.cargoair.loading.adapter.in.rest;

import be.kdg.cargoair.loading.domain.deck.FloorPlan;
import be.kdg.cargoair.loading.domain.deck.Position;

import java.util.ArrayList;
import java.util.List;

// the positions nose to tail, so the frontend can draw the deck
public record FloorPlanResponse(List<PositionResponse> positions, String door) {

    public record PositionResponse(String code, String side) {
    }

    public static FloorPlanResponse from(FloorPlan floorPlan) {
        List<PositionResponse> positions = new ArrayList<>();
        for (Position position : floorPlan.positions()) {
            positions.add(new PositionResponse(position.code(), floorPlan.sideOf(position).name()));
        }
        return new FloorPlanResponse(positions, floorPlan.door().code());
    }
}
