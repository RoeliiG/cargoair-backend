package be.kdg.cargoair.loading.adapter.in.rest;

import be.kdg.cargoair.loading.domain.deck.Boeing747FreighterMainDeck;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/floor-plans")
public class FloorPlanController {

    @GetMapping("/b747-400f")
    public FloorPlanResponse boeing747() {
        return FloorPlanResponse.from(new Boeing747FreighterMainDeck());
    }
}
