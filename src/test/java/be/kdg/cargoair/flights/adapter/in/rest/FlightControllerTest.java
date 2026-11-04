package be.kdg.cargoair.flights.adapter.in.rest;

import be.kdg.cargoair.common.Airport;
import be.kdg.cargoair.flights.domain.Flight;
import be.kdg.cargoair.flights.domain.FlightId;
import be.kdg.cargoair.flights.domain.exceptions.FinalLoadNotReceivedException;
import be.kdg.cargoair.flights.domain.exceptions.FlightNotFoundException;
import be.kdg.cargoair.flights.port.in.ChangeDelayUseCase;
import be.kdg.cargoair.flights.port.in.FindFlightsQuery;
import be.kdg.cargoair.flights.port.in.FlightFilter;
import be.kdg.cargoair.flights.port.in.GetFlightQuery;
import be.kdg.cargoair.flights.port.in.RecordActualArrivalUseCase;
import be.kdg.cargoair.flights.port.in.RecordActualDepartureUseCase;
import be.kdg.cargoair.flights.port.in.RegisterDelayCommand;
import be.kdg.cargoair.flights.port.in.RegisterDelayUseCase;
import be.kdg.cargoair.flights.port.in.RemoveDelayUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {FlightController.class, DelayController.class})
class FlightControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FindFlightsQuery findFlightsQuery;
    @MockitoBean
    private GetFlightQuery getFlightQuery;
    @MockitoBean
    private RecordActualDepartureUseCase recordActualDepartureUseCase;
    @MockitoBean
    private RecordActualArrivalUseCase recordActualArrivalUseCase;
    @MockitoBean
    private RegisterDelayUseCase registerDelayUseCase;
    @MockitoBean
    private ChangeDelayUseCase changeDelayUseCase;
    @MockitoBean
    private RemoveDelayUseCase removeDelayUseCase;

    private Flight flight(String flightNumber, String std) {
        Instant departure = Instant.parse(std);
        return Flight.create(flightNumber, new Airport("BRU"), new Airport("JFK"), "SXBAA", departure,
                departure.plusSeconds(8 * 3600));
    }

    @Test
    void listWithoutFiltersAsksForTodayAndKeepsTheStdOrder() throws Exception {
        when(findFlightsQuery.findFlights(any())).thenReturn(List.of(
                flight("HJ221", "2027-01-09T06:30:00Z"), flight("HJ223", "2027-01-09T09:00:00Z")));

        mockMvc.perform(get("/api/flights"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].flightNumber").value("HJ221"))
                .andExpect(jsonPath("$[1].flightNumber").value("HJ223"))
                .andExpect(jsonPath("$[0].state").value("SCHEDULED"));

        // a null date means today, the query fills it in with the clock
        verify(findFlightsQuery).findFlights(new FlightFilter(null, null, null, null, null));
    }

    @Test
    void unknownFlightIsNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(getFlightQuery.getFlight(FlightId.of(id)))
                .thenThrow(new FlightNotFoundException("Flight " + id + " not found"));

        mockMvc.perform(get("/api/flights/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Flight " + id + " not found"));
    }

    @Test
    void departureWithoutFinalLoadIsAConflictWithTheReason() throws Exception {
        when(recordActualDepartureUseCase.recordActualDeparture(any()))
                .thenThrow(new FinalLoadNotReceivedException("final load (CPM) not received yet"));

        mockMvc.perform(post("/api/flights/" + UUID.randomUUID() + "/actual-departure")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"atd\": \"2027-01-09T06:35:00Z\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("final load (CPM) not received yet"));
    }

    @Test
    void zeroMinuteDelayIsABadRequestNamingTheMinutes() throws Exception {
        Flight flight = flight("HJ221", "2027-01-09T06:30:00Z");
        // the real flight decides, so the message is the one the domain gives
        when(registerDelayUseCase.registerDelay(any())).thenAnswer(invocation -> {
            RegisterDelayCommand command = invocation.getArgument(0);
            flight.registerDelay(command.kind(), command.minutes(), command.code(), command.description());
            return flight;
        });

        mockMvc.perform(post("/api/flights/" + flight.getId().uuid() + "/delays")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"kind\": \"DEPARTURE\", \"minutes\": 0, \"code\": 93, \"description\": \"late\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("minutes")));
    }

    @Test
    void delayWithoutMinutesIsABadRequestNamingTheField() throws Exception {
        mockMvc.perform(post("/api/flights/" + UUID.randomUUID() + "/delays")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"kind\": \"DEPARTURE\", \"code\": 93, \"description\": \"late\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("minutes")));
    }
}
