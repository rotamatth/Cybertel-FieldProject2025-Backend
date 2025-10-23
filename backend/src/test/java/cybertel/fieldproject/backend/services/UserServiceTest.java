package cybertel.fieldproject.backend.services;

import cybertel.fieldproject.backend.DTOs.UserDTO;
import cybertel.fieldproject.backend.entities.User;
import cybertel.fieldproject.backend.exception.UserAuthenticationException;
import cybertel.fieldproject.backend.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("UserService – unit tests")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @MockitoBean
    private UserService service;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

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

    @Test
    @DisplayName("syncAuthenticatedUser: creates new user when not found")
    void sync_createsWhenNotFound() {
        Jwt token = jwt("kc-1", "mat", "m@cyber", "Matthias", "Rota");

        when(userRepository.findByKeycloakId("kc-1")).thenReturn(Optional.empty());
        // Save returns an entity; we can echo back the built entity:
        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        when(userRepository.save(saved.capture()))
                .thenAnswer(inv -> inv.getArgument(0));

        UserDTO dto = service.syncAuthenticatedUser(token);

        verify(userRepository).findByKeycloakId("kc-1");
        verify(userRepository).save(any(User.class));
        assertEquals("mat", dto.username());
        assertEquals("m@cyber", dto.email());
        assertEquals("Matthias", dto.firstName());
        assertEquals("Rota", dto.lastName());

        User persisted = saved.getValue();
        assertEquals("kc-1", persisted.getKeycloakId());
    }

    @Test
    @DisplayName("syncAuthenticatedUser: updates existing user when fields changed")
    void sync_updatesWhenChanged() {
        Jwt existingJwt = jwt("kc-1", "mat", "old@x", "Old", "Name");
        User existing = User.fromJwt(existingJwt);

        Jwt newJwt = jwt("kc-1", "mat2", "new@x", "New", "Name");

        when(userRepository.findByKeycloakId("kc-1")).thenReturn(Optional.of(existing));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserDTO dto = service.syncAuthenticatedUser(newJwt);

        verify(userRepository).findByKeycloakId("kc-1");
        verify(userRepository).save(existing); // save called because updateFromJwt returned true
        assertEquals("mat2", dto.username());
        assertEquals("new@x", dto.email());
        assertEquals("New", dto.firstName());
        assertEquals("Name", dto.lastName());
    }

    @Test
    @DisplayName("syncAuthenticatedUser: does not save when nothing changes")
    void sync_noSaveWhenUnchanged() {
        Jwt jwt = jwt("kc-1", "mat", "m@x", "F", "L");
        User existing = User.fromJwt(jwt);

        when(userRepository.findByKeycloakId("kc-1")).thenReturn(Optional.of(existing));

        UserDTO dto = service.syncAuthenticatedUser(jwt);

        verify(userRepository).findByKeycloakId("kc-1");
        verify(userRepository, never()).save(any());
        assertEquals("mat", dto.username());
        assertEquals("m@x", dto.email());
        assertEquals("F", dto.firstName());
        assertEquals("L", dto.lastName());
    }

    @Test
    @DisplayName("syncAuthenticatedUser: throws when JWT lacks 'sub'")
    void sync_missingSubThrows() {
        Jwt bad = jwt(null, "u", "e", null, null);
        assertThrows(UserAuthenticationException.class,
                () -> service.syncAuthenticatedUser(bad));
        verifyNoInteractions(userRepository);
    }
}