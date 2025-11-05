package cybertel.fieldproject.backend.DTOs;

import cybertel.fieldproject.backend.entities.User;
import cybertel.fieldproject.backend.support.JwtTestUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("UserDTO mapping")
class UserDtoTest {

    @Test
    @DisplayName("fromEntity returns null when provided entity is null")
    void fromEntityNullSafe() {
        assertNull(UserDTO.fromEntity(null));
    }

    @Test
    @DisplayName("maps all fields from entity")
    void fromEntityMapsFields() {
        User user = new User("kc-1", "preferred", "user@example.com", "First", "Last");

        UserDTO dto = UserDTO.fromEntity(user);

        assertEquals("user@example.com", dto.email());
        assertEquals("preferred", dto.username());
        assertEquals("First", dto.firstName());
        assertEquals("Last", dto.lastName());
    }

    @Test
    @DisplayName("round-trip from JWT entity to DTO retains fallback username and claims")
    void roundTripFromJwt() {
        User entity = User.fromJwt(JwtTestUtils.jwt("kc-123", "", "user@example.com", "Given", "Family"));

        UserDTO dto = UserDTO.fromEntity(entity);

        assertEquals(entity.getEmail(), dto.email());
        assertEquals(entity.getUsername(), dto.username());
        assertEquals("Given", dto.firstName());
        assertEquals("Family", dto.lastName());
    }
}