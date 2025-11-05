package cybertel.fieldproject.backend.support;

import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.function.Consumer;

/**
 * Shared helpers for building {@link Jwt} instances in tests.
 */
public final class JwtTestUtils {

    private JwtTestUtils() {
        // utility class
    }

    /**
     * Builds a {@link Jwt} with default headers and timestamps, allowing
     * customization of claims via the provided builder consumer.
     *
     * @param customizer a function that applies custom claims to the builder
     * @return a fully built Jwt instance
     */
    public static Jwt jwt(Consumer<Jwt.Builder> customizer) {
        Jwt.Builder builder = Jwt.withTokenValue("test-token")
                .header("alg", "none")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600));
        customizer.accept(builder);
        return builder.build();
    }

    /**
     * Convenience overload for common claim combinations.
     *
     * @param sub        the subject claim
     * @param username   preferred username claim
     * @param email      email claim
     * @param firstName  given name claim
     * @param lastName   family name claim
     * @return a Jwt with the specified claims set
     */
    public static Jwt jwt(String sub, String username, String email, String firstName, String lastName) {
        return jwt(builder -> {
            if (sub != null) {
                builder.claim("sub", sub);
            }
            if (username != null) {
                builder.claim("preferred_username", username);
            }
            if (email != null) {
                builder.claim("email", email);
            }
            if (firstName != null) {
                builder.claim("given_name", firstName);
            }
            if (lastName != null) {
                builder.claim("family_name", lastName);
            }
        });
    }
}