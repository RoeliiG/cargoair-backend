package be.kdg.cargoair.loading.adapter.in.rest;

import be.kdg.cargoair.loading.domain.Flight;
import be.kdg.cargoair.loading.domain.LoadPolicy;
import be.kdg.cargoair.loading.domain.LoadingWindow;
import be.kdg.cargoair.loading.domain.Uld;
import be.kdg.cargoair.loading.domain.checks.CheckResult;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

// everything the load planner sees for one flight, the checks are run fresh every time
public record LoadResponse(UUID flightId, String flightNumber, LocalDate scheduledDepartureDate,
                           String departureAirport, String destination, Instant std, Instant etd,
                           boolean departed, boolean loadFinal,
                           Instant windowOpens, Instant windowCloses, boolean windowOpen,
                           List<UldResponse> ulds, List<CheckResult> report) {

    public static LoadResponse from(Flight flight, LoadPolicy policy, Instant now) {
        Map<Uld, List<Uld>> blocked = flight.blockedUlds();
        List<UldResponse> ulds = new ArrayList<>();
        for (Uld uld : flight.getUlds()) {
            ulds.add(UldResponse.from(uld, blocked.getOrDefault(uld, List.of())));
        }
        LoadingWindow window = flight.window(policy);
        return new LoadResponse(flight.getId().uuid(), flight.getKey().flightNumber(),
                flight.getKey().scheduledDepartureDate(), flight.getKey().departureAirport().code(),
                flight.getDestination().code(), flight.getScheduledDeparture(), flight.getEstimatedDeparture(),
                flight.isDeparted(), flight.isLoadFinal(),
                window.opens(), window.closes(), window.isOpenAt(now),
                ulds, flight.report(policy).results());
    }
}
