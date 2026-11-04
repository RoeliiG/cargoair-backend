package be.kdg.cargoair.flights.adapter.in.rest;

import be.kdg.cargoair.flights.domain.FlightPolicy;
import be.kdg.cargoair.flights.port.in.GetFlightPolicyQuery;
import be.kdg.cargoair.flights.port.in.UpdateFlightPolicyCommand;
import be.kdg.cargoair.flights.port.in.UpdateFlightPolicyUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Duration;
import java.time.Period;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = FlightPolicyController.class)
class FlightPolicyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GetFlightPolicyQuery getFlightPolicyQuery;
    @MockitoBean
    private UpdateFlightPolicyUseCase updateFlightPolicyUseCase;

    @Test
    void updateIsAppliedAndReturned() throws Exception {
        when(updateFlightPolicyUseCase.updateFlightPolicy(any()))
                .thenReturn(new FlightPolicy(Duration.ofMinutes(10), Period.ofDays(3)));

        mockMvc.perform(put("/api/policy/flights")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"actualTimeToleranceMinutes\": 10, \"retentionDays\": 3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.actualTimeToleranceMinutes").value(10))
                .andExpect(jsonPath("$.retentionDays").value(3));

        verify(updateFlightPolicyUseCase).updateFlightPolicy(new UpdateFlightPolicyCommand(10, 3));
    }

    @Test
    void missingFieldIsABadRequestNamingIt() throws Exception {
        mockMvc.perform(put("/api/policy/flights")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"actualTimeToleranceMinutes\": 10}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("retentionDays")));
    }
}
