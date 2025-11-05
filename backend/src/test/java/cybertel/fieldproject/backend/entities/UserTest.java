package cybertel.fieldproject.backend.entities;

import cybertel.fieldproject.backend.support.JwtTestUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("User entity – JWT helpers")
class UserTest {

    @Nested
    @DisplayName("fromJwt")
    class FromJwt {

        @Test
        @DisplayName("throws when 'sub' claim missing or blank")
        void missingSub() {
            Jwt withoutSub = JwtTestUtils.jwt(builder -> builder.claim("email", "user@example.com"));
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> User.fromJwt(withoutSub));
            assertEquals("JWT is missing required 'sub' claim", ex.getMessage());

            Jwt blankSub = JwtTestUtils.jwt(builder -> builder.claim("sub", " "));
            assertThrows(IllegalArgumentException.class, () -> User.fromJwt(blankSub));
        }

        @Test
        @DisplayName("uses username when present, otherwise falls back to subject")
        void usernameFallback() {
            Jwt claims = JwtTestUtils.jwt("kc-1", null, "mail@example.com", "First", "Last");
            User user = User.fromJwt(claims);

            assertEquals("kc-1", user.getUsername(), "username should fallback to Keycloak id when claim missing");
            assertEquals("mail@example.com", user.getEmail());
            assertEquals("First", user.getFirstName());
            assertEquals("Last", user.getLastName());
        }
    }

    @Nested
    @DisplayName("updateFromJwt")
    class UpdateFromJwt {

        @Test
        @DisplayName("throws when JWT subject mismatches existing keycloak id")
        void mismatchedSubject() {
            User user = new User("kc-1", "user", "user@example.com", null, null);
            Jwt otherSubject = JwtTestUtils.jwt("kc-2", "user", "user@example.com", null, null);

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> user.updateFromJwt(otherSubject));
            assertEquals("JWT subject does not match persisted keycloakId", ex.getMessage());
        }

        @Test
        @DisplayName("updates fields and reports change when claims differ")
        void updatesFields() {
            Jwt initial = JwtTestUtils.jwt("kc-1", "user", "old@example.com", "Old", "Name");
            User user = User.fromJwt(initial);

            Jwt refreshed = JwtTestUtils.jwt("kc-1", "user-2", "new@example.com", "New", "Name");
            boolean changed = user.updateFromJwt(refreshed);

            assertTrue(changed, "updateFromJwt should return true when any field changes");
            assertEquals("user-2", user.getUsername());
            assertEquals("new@example.com", user.getEmail());
            assertEquals("New", user.getFirstName());
            assertEquals("Name", user.getLastName());
        }

        @Test
        @DisplayName("uses fallback when username claim blank while preserving stored username")
        void retainsExistingUsernameWhenBlankClaim() {
            Jwt initial = JwtTestUtils.jwt("kc-1", "user", "mail@example.com", null, null);
            User user = User.fromJwt(initial);

            Jwt blankUsername = JwtTestUtils.jwt(builder -> builder
                    .claim("sub", "kc-1")
                    .claim("preferred_username", "  ")
                    .claim("email", "mail@example.com"));

            boolean changed = user.updateFromJwt(blankUsername);

            assertFalse(changed, "No update expected when only blank username supplied");
            assertEquals("user", user.getUsername());
        }

        @Test
        @DisplayName("returns false when all claims match current state")
        void noChanges() {
            Jwt claims = JwtTestUtils.jwt("kc-1", "user", "mail@example.com", "First", "Last");
            User user = User.fromJwt(claims);

            boolean changed = user.updateFromJwt(claims);
            assertFalse(changed);
        }
    }
}