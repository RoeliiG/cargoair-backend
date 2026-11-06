package be.kdg.cargoair.config;

import be.kdg.cargoair.loading.adapter.in.rest.FloorPlanController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// the base rule, for an endpoint where someone forgot @PreAuthorize
@WebMvcTest(controllers = FloorPlanController.class)
@Import(SecurityConfiguration.class)
class SecurityConfigurationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void tokenWithoutOneOfOurRolesIsForbidden() throws Exception {
        mockMvc.perform(get("/api/floor-plans/b747-400f").with(jwt()))
                .andExpect(status().isForbidden());
    }

    @Test
    void tokenWithOneOfOurRolesGetsThrough() throws Exception {
        mockMvc.perform(get("/api/floor-plans/b747-400f")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_load_planner"))))
                .andExpect(status().isOk());
    }
}
