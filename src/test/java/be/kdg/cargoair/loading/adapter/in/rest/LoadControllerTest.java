package be.kdg.cargoair.loading.adapter.in.rest;

import be.kdg.cargoair.common.Airport;
import be.kdg.cargoair.common.FlightKey;
import be.kdg.cargoair.loading.domain.FlightId;
import be.kdg.cargoair.loading.port.in.AnnounceFlightCommand;
import be.kdg.cargoair.loading.port.in.AnnounceFlightUseCase;
import be.kdg.cargoair.loading.port.in.BookUldCommand;
import be.kdg.cargoair.loading.port.in.BookUldUseCase;
import be.kdg.cargoair.loading.port.in.FlightMessageCommand;
import be.kdg.cargoair.loading.port.in.RemoveLoadingFlightUseCase;
import be.kdg.cargoair.loading.domain.UldCode;
import be.kdg.cargoair.loading.domain.Weight;
import be.kdg.cargoair.loading.domain.WeightUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Random;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// a flight two hours from now, so the loading window is open while the test runs
@SpringBootTest
class LoadControllerTest {

    private static final SimpleGrantedAuthority FLIGHT_PLANNER = new SimpleGrantedAuthority("ROLE_flight_planner");
    private static final SimpleGrantedAuthority LOAD_PLANNER = new SimpleGrantedAuthority("ROLE_load_planner");
    private static final SimpleGrantedAuthority ADMIN = new SimpleGrantedAuthority("ROLE_admin");

    @Autowired
    private WebApplicationContext context;
    @Autowired
    private AnnounceFlightUseCase announceFlightUseCase;
    @Autowired
    private BookUldUseCase bookUldUseCase;
    @Autowired
    private RemoveLoadingFlightUseCase removeLoadingFlightUseCase;

    private MockMvc mockMvc;
    private FlightId flightId;
    private String flightNumber;
    private int day;

    @BeforeEach
    void announceFlightWithTwoUlds() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        flightId = FlightId.of(UUID.randomUUID());
        Instant std = Instant.now().plus(2, ChronoUnit.HOURS).truncatedTo(ChronoUnit.MINUTES);
        flightNumber = "HJ" + (1000 + new Random().nextInt(9000));
        FlightKey key = new FlightKey(flightNumber, std.atZone(ZoneOffset.UTC).toLocalDate(), new Airport("BRU"));
        announceFlightUseCase.announceFlight(new AnnounceFlightCommand(UUID.randomUUID(), flightId, 1, key,
                new Airport("ATH"), std));
        day = key.scheduledDepartureDate().getDayOfMonth();
        book(flightNumber, day, "AKE10001R7");
        book(flightNumber, day, "AKE10002R7");
    }

    @AfterEach
    void removeFlight() {
        removeLoadingFlightUseCase.removeFlight(new FlightMessageCommand(UUID.randomUUID(), flightId, 2));
    }

    @Test
    void loadShowsTheUldsTheWindowAndTheChecks() throws Exception {
        mockMvc.perform(get(url()).with(jwt().authorities(LOAD_PLANNER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ulds.length()").value(2))
                .andExpect(jsonPath("$.windowOpen").value(true))
                .andExpect(jsonPath("$.report.length()").value(3));
    }

    @Test
    void givingAPositionAnswersWithTheNewLoad() throws Exception {
        mockMvc.perform(put(url() + "/ulds/AKE10001R7/position").with(jwt().authorities(LOAD_PLANNER))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"position\": \"CL\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ulds[?(@.code == 'AKE10001R7')].position").value("CL"));

        mockMvc.perform(delete(url() + "/ulds/AKE10001R7/position").with(jwt().authorities(LOAD_PLANNER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ulds[?(@.position == 'CL')]").isEmpty());
    }

    @Test
    void positionNotOnTheFloorPlanIsAConflict() throws Exception {
        mockMvc.perform(put(url() + "/ulds/AKE10001R7/position").with(jwt().authorities(LOAD_PLANNER))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"position\": \"ZL\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void positionAfterTheWindowIsAConflictWithTheReason() throws Exception {
        FlightId departedId = FlightId.of(UUID.randomUUID());
        Instant std = Instant.now().minus(1, ChronoUnit.HOURS).truncatedTo(ChronoUnit.MINUTES);
        String number = "HJ" + (1000 + new Random().nextInt(9000));
        FlightKey key = new FlightKey(number, std.atZone(ZoneOffset.UTC).toLocalDate(), new Airport("BRU"));
        announceFlightUseCase.announceFlight(new AnnounceFlightCommand(UUID.randomUUID(), departedId, 1, key,
                new Airport("ATH"), std));
        book(number, key.scheduledDepartureDate().getDayOfMonth(), "AKE10004R7");

        mockMvc.perform(put("/api/flights/" + departedId.uuid() + "/load/ulds/AKE10004R7/position").with(jwt().authorities(LOAD_PLANNER))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"position\": \"CL\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("is closed")));

        removeLoadingFlightUseCase.removeFlight(new FlightMessageCommand(UUID.randomUUID(), departedId, 2));
    }

    @Test
    void floorPlanHas34PositionsAndTheDoorAtRl() throws Exception {
        mockMvc.perform(get("/api/floor-plans/b747-400f").with(jwt().authorities(LOAD_PLANNER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.positions.length()").value(34))
                .andExpect(jsonPath("$.door").value("RL"));
    }

    @Test
    void invalidPolicyIsABadRequestNamingTheField() throws Exception {
        mockMvc.perform(put("/api/policy/loads").with(jwt().authorities(ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"windowOpeningMinutes\": 180, \"windowClosingMinutes\": 30, "
                                + "\"maxLateralDifferencePercent\": -1, \"offloadingKind\": \"HARD\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString("Max lateral difference")));
    }

    @Test
    void unknownFlightIsNotFound() throws Exception {
        mockMvc.perform(get("/api/flights/" + UUID.randomUUID() + "/load").with(jwt().authorities(LOAD_PLANNER)))
                .andExpect(status().isNotFound());
    }

    @Test
    void finalLoadNeedsTheSoftWarningConfirmed() throws Exception {
        book(flightNumber, day, "AKE10003R7");
        place("AKE10001R7", "CL");
        place("AKE10002R7", "CR");

        mockMvc.perform(post(url() + "/final").with(jwt().authorities(LOAD_PLANNER))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"confirmedWarnings\": []}"))
                .andExpect(status().isConflict());
        mockMvc.perform(post(url() + "/final").with(jwt().authorities(LOAD_PLANNER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"confirmedWarnings\": [\"Not all cargo loaded\"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.loadFinal").value(true));
    }

    @Test
    void withoutATokenTheLoadIsUnauthorized() throws Exception {
        mockMvc.perform(get(url()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void flightPlannerSeesTheLoadButDoesNotChangeIt() throws Exception {
        mockMvc.perform(get(url()).with(jwt().authorities(FLIGHT_PLANNER)))
                .andExpect(status().isOk());
        mockMvc.perform(put(url() + "/ulds/AKE10001R7/position").with(jwt().authorities(FLIGHT_PLANNER))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"position\": \"CL\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get(url()).with(jwt().authorities(LOAD_PLANNER)))
                .andExpect(jsonPath("$.ulds[?(@.position == 'CL')]").isEmpty());
    }

    @Test
    void adminDoesNotChangeTheLoad() throws Exception {
        mockMvc.perform(post(url() + "/check").with(jwt().authorities(ADMIN)))
                .andExpect(status().isForbidden());
    }

    @Test
    void loadPlannerDoesNotChangeThePolicy() throws Exception {
        mockMvc.perform(put("/api/policy/loads").with(jwt().authorities(LOAD_PLANNER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"windowOpeningMinutes\": 720, \"windowClosingMinutes\": 20, "
                                + "\"maxLateralDifferencePercent\": 10, \"offloadingKind\": \"HARD\"}"))
                .andExpect(status().isForbidden());
    }

    private void place(String code, String position) throws Exception {
        mockMvc.perform(put(url() + "/ulds/" + code + "/position").with(jwt().authorities(LOAD_PLANNER))
                .contentType(MediaType.APPLICATION_JSON).content("{\"position\": \"" + position + "\"}"));
    }

    private void book(String flightNumber, int day, String code) {
        bookUldUseCase.bookUld(new BookUldCommand(UUID.randomUUID(), flightNumber, day, new Airport("BRU"),
                new UldCode(code), new Weight(new BigDecimal("1000"), WeightUnit.KG), new Airport("ATH")));
    }

    private String url() {
        return "/api/flights/" + flightId.uuid() + "/load";
    }
}
