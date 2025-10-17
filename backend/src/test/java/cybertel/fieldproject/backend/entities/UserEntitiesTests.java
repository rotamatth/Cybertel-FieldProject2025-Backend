package cybertel.fieldproject.backend.entities;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("User entity – exhaustive unit tests")
class UserEntityTest {

    private static Jwt jwt(String sub, String username, String email, String first, String last) {
        Jwt.Builder b = Jwt.withTokenValue("t")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .header("alg", "none");
        if (sub != null) b.claim("sub", sub);
        if (username != null) b.claim("preferred_username", username);
        if (email != null) b.claim("email", email);
        if (first != null) b.claim("given_name", first);
        if (last != null) b.claim("family_name", last);
        return b.build();
    }

    @Nested
    class FromJwt {

        @Test
        @DisplayName("Builds a full User from all claims")
        void fullClaims() {
            Jwt jwt = jwt("kc-123", "mat", "m@cyber.tel", "Matthias", "Rota");
            User u = User.fromJwt(jwt);

            assertNotNull(u);
            assertEquals("kc-123", u.getKeycloakId());
            assertEquals("mat", u.getUsername());
            assertEquals("m@cyber.tel", u.getEmail());
            assertEquals("Matthias", u.getFirstName());
            assertEquals("Rota", u.getLastName());
        }

        @Test
        @DisplayName("Missing optional claims → first/last stay null")
        void missingOptional() {
            Jwt jwt = jwt("kc-1", "mat", "m@cyber.tel", null, null);
            User u = User.fromJwt(jwt);
            assertNotNull(u);
            assertNull(u.getFirstName());
            assertNull(u.getLastName());
        }

        @Test
        @DisplayName("Blank username → fallback to keycloakId (your impl comment)")
        void blankUsernameFallsBack() {
            Jwt jwt = jwt("kc-1", "", "m@x", null, null);
            User u = User.fromJwt(jwt);
            assertEquals("kc-1", u.getUsername(), "username should fallback to keycloakId when blank");
        }


    }

    @Nested
    class UpdateFromJwt {

        @Test
        @DisplayName("Returns true when at least one field changes")
        void returnsTrueOnChange() {
            User u = User.fromJwt(jwt("kc-1", "mat", "old@x", "Old", "Name"));
            boolean changed = u.updateFromJwt(jwt("kc-1", "mat2", "new@x", "New", "Name"));
            assertTrue(changed);
            assertEquals("mat2", u.getUsername());
            assertEquals("new@x", u.getEmail());
            assertEquals("New", u.getFirstName());
            assertEquals("Name", u.getLastName());
        }

        @Test
        @DisplayName("Returns false when no field changes")
        void returnsFalseWhenSame() {
            Jwt j = jwt("kc-1", "mat", "m@x", "F", "L");
            User u = User.fromJwt(j);
            assertFalse(u.updateFromJwt(j));
        }

        @Test
        @DisplayName("Null JWT is ignored (no change)")
        void updateNullJwt() {
            User u = User.fromJwt(jwt("kc-1", "mat", "m@x", "F", "L"));
            assertFalse(u.updateFromJwt(null));
        }
    }

    @Nested
    class EqualityAndHashCode {

        @Test
        @DisplayName("Same keycloakId → equal (reflects your typical identity semantics)")
        void equalByKeycloakId() {
            User a = User.fromJwt(jwt("same", "u1", "e1", null, null));
            User b = User.fromJwt(jwt("same", "u2", "e2", null, null));
            assertEquals(a, b);
            assertEquals(a.hashCode(), b.hashCode());
        }

        @Test
        @DisplayName("Different keycloakId → not equal")
        void notEqualWhenDifferentKeycloakId() {
            User a = User.fromJwt(jwt("A", "u", "e", null, null));
            User b = User.fromJwt(jwt("B", "u", "e", null, null));
            assertNotEquals(a, b);
        }
    }

    @Test
    @DisplayName("Getters/Setters sanity")
    void gettersSetters() {
        User u = new User();
        u.setUsername("x");
        u.setEmail("e@x");
        u.setFirstName("F");
        u.setLastName("L");
        assertEquals("x", u.getUsername());
        assertEquals("e@x", u.getEmail());
        assertEquals("F", u.getFirstName());
        assertEquals("L", u.getLastName());
    }
}