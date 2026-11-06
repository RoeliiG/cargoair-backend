package be.kdg.cargoair.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class KeycloakRealmRoleConverterTest {

    private final KeycloakRealmRoleConverter converter = new KeycloakRealmRoleConverter();

    @Test
    void eachRealmRoleBecomesARoleAuthority() {
        Jwt jwt = jwt().claim("realm_access", Map.of("roles", List.of("flight_planner", "admin"))).build();

        assertThat(converter.convert(jwt))
                .extracting(GrantedAuthority::getAuthority)
                .containsExactlyInAnyOrder("ROLE_flight_planner", "ROLE_admin");
    }

    @Test
    void tokenWithoutRealmAccessHasNoAuthorities() {
        Jwt jwt = jwt().claim("preferred_username", "flightplanner").build();

        assertThat(converter.convert(jwt)).isEmpty();
    }

    private static Jwt.Builder jwt() {
        return Jwt.withTokenValue("token").header("alg", "none");
    }
}
