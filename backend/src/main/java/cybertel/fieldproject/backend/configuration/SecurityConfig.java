package cybertel.fieldproject.backend.configuration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Configures application-wide Spring Security settings.
 *
 * Responsibilities:
 * - Enables JWT-based authentication using Keycloak.
 * - Disables CSRF (stateless API).
 * - Configures CORS for allowed frontend origins.
 * - Enforces stateless session management for REST APIs.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig{

    @Autowired
    private JwtConverter jwtConverter;

    /**
     * Defines the main security filter chain for all HTTP requests.
     *
     * Configuration:
     * - CSRF disabled for REST APIs.
     * - CORS configured for allowed origins and methods.
     * - All endpoints require authentication.
     * - OAuth2 Resource Server enabled with JWT validation.
     * - Stateless session policy enforced.
     *
     * @param http the {@link HttpSecurity} builder
     * @return a configured {@link SecurityFilterChain}
     * @throws Exception if the security setup fails
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .authorizeHttpRequests((authorize)-> authorize
                        .anyRequest().authenticated())
                .oauth2ResourceServer(
                        (oauth2)-> oauth2.jwt(
                                jwt-> jwt.jwtAuthenticationConverter(jwtConverter)
                        ))
                .sessionManagement(
                        session-> session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS)
                );

        return http.build();
    }

    /**
     * Configures Cross-Origin Resource Sharing (CORS) for the backend.
     * Allows frontend requests from specified development and mobile origins.
     *
     * @return a {@link CorsConfigurationSource} with allowed origins, methods, and headers
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        // Allowed frontend origins
        config.setAllowedOrigins(List.of(
                "http://localhost",
                "http://localhost:8100",
                "http://10.21.72.53",
                "http://10.21.72.53:8100",
                "capacitor://localhost"
        ));
        // Allowed HTTP methods and headers
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        config.setAllowedHeaders(List.of("*"));
        config.setExposedHeaders(List.of("Authorization"));
        config.setAllowCredentials(true);

        // Apply configuration globally
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}