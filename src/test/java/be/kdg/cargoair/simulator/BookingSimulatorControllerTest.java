package be.kdg.cargoair.simulator;

import be.kdg.cargoair.config.SecurityConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// the simulator only exists in the dev profile and only the admin may use it
@WebMvcTest(controllers = BookingSimulatorController.class)
@Import(SecurityConfiguration.class)
@ActiveProfiles("dev")
class BookingSimulatorControllerTest {

    private static final SimpleGrantedAuthority LOAD_PLANNER = new SimpleGrantedAuthority("ROLE_load_planner");
    private static final SimpleGrantedAuthority ADMIN = new SimpleGrantedAuthority("ROLE_admin");

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private RabbitTemplate rabbitTemplate;
    @MockitoBean
    private MessageConverter jsonMessageConverter;

    @Test
    void adminSimulatesABooking() throws Exception {
        mockMvc.perform(book().with(jwt().authorities(ADMIN)))
                .andExpect(status().isAccepted());

        verify(rabbitTemplate).send(anyString(), anyString(), any());
    }

    @Test
    void loadPlannerDoesNotSimulate() throws Exception {
        mockMvc.perform(book().with(jwt().authorities(LOAD_PLANNER)))
                .andExpect(status().isForbidden());

        verify(rabbitTemplate, never()).send(anyString(), anyString(), any(Message.class));
    }

    @Test
    void withoutATokenItIsUnauthorized() throws Exception {
        mockMvc.perform(book())
                .andExpect(status().isUnauthorized());
    }

    private MockHttpServletRequestBuilder book() {
        return post("/api/simulator/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content("[{\"flightNumber\": \"HJ221\", \"scheduledDepartureDate\": \"2026-11-11\", "
                        + "\"departureAirport\": \"BRU\", \"uldCode\": \"AKE16689R7\", \"weight\": 1000, "
                        + "\"weightUnit\": \"KG\", \"destination\": \"JFK\"}]");
    }
}
