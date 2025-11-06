package cybertel.fieldproject.backend.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import static org.mockito.Mockito.mock;

/**
 * Test configuration that provides a mock JwtDecoder bean
 * so Spring Security does not attempt to connect to Keycloak
 * or resolve environment variables.
 */
@TestConfiguration
public class SecurityTestConfig {

    @Bean
    public JwtDecoder jwtDecoder() {
        // Return a mocked decoder to bypass Keycloak validation
        return mock(JwtDecoder.class);
    }
}