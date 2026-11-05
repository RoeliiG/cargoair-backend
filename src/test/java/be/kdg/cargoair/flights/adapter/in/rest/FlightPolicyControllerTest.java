package be.kdg.cargoair.flights.adapter.in.rest;

import be.kdg.cargoair.config.SecurityConfiguration;
import be.kdg.cargoair.flights.domain.FlightPolicy;
import be.kdg.cargoair.flights.port.in.GetFlightPolicyQuery;
import be.kdg.cargoair.flights.port.in.UpdateFlightPolicyCommand;
import be.kdg.cargoair.flights.port.in.UpdateFlightPolicyUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.Duration;
import java.time.Period;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = FlightPolicyController.class)
@Import(SecurityConfiguration.class)
class FlightPolicyControllerTest {

    private static final SimpleGrantedAuthority FLIGHT_PLANNER = new SimpleGrantedAuthority("ROLE_flight_planner");
    private static final SimpleGrantedAuthority LOAD_PLANNER = new SimpleGrantedAuthority("ROLE_load_planner");
    private static final SimpleGrantedAuthority ADMIN = new SimpleGrantedAuthority("ROLE_admin");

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
                        .with(jwt().authorities(ADMIN))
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
                        .with(jwt().authorities(ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"actualTimeToleranceMinutes\": 10}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("retentionDays")));
    }

    @Test
    void flightPlannerDoesNotChangeThePolicy() throws Exception {
        mockMvc.perform(updatePolicyAs(FLIGHT_PLANNER))
                .andExpect(status().isForbidden());

        verify(updateFlightPolicyUseCase, never()).updateFlightPolicy(any());
    }

    @Test
    void loadPlannerDoesNotChangeThePolicy() throws Exception {
        mockMvc.perform(updatePolicyAs(LOAD_PLANNER))
                .andExpect(status().isForbidden());

        verify(updateFlightPolicyUseCase, never()).updateFlightPolicy(any());
    }

    private MockHttpServletRequestBuilder updatePolicyAs(SimpleGrantedAuthority role) {
        return put("/api/policy/flights")
                .with(jwt().authorities(role))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"actualTimeToleranceMinutes\": 10, \"retentionDays\": 3}");
    }
}
