package cybertel.fieldproject.backend.services;

import cybertel.fieldproject.backend.DTOs.UserDTO;
import cybertel.fieldproject.backend.entities.User;
import cybertel.fieldproject.backend.exception.UserAuthenticationException;
import cybertel.fieldproject.backend.repositories.UserRepository;
import cybertel.fieldproject.backend.support.JwtTestUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService – syncAuthenticatedUser")
class UserServiceTest {

    /**
     * Mocks is used to mock the repository.*/
    @Mock
    private UserRepository userRepository;

    /**
     * InjectMocks is used to inject the mocked repository into the service under test.*/
    @InjectMocks
    private UserService userService;

    @Test
    @DisplayName("creates new user when repository has no record")
    void createsNewUser() {
        Jwt jwt = JwtTestUtils.jwt("kc-1", "username", "user@example.com", "First", "Last");
        when(userRepository.findByKeycloakId("kc-1")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserDTO dto = userService.syncAuthenticatedUser(jwt);

        assertEquals("username", dto.username());
        assertEquals("user@example.com", dto.email());
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("updates existing user and saves when claims change")
    void updatesExistingUser() {
        Jwt originalJwt = JwtTestUtils.jwt("kc-1", "original", "old@example.com", "Old", "Name");
        User existing = User.fromJwt(originalJwt);
        Jwt newJwt = JwtTestUtils.jwt("kc-1", "updated", "new@example.com", "New", "Name");

        when(userRepository.findByKeycloakId("kc-1")).thenReturn(Optional.of(existing));
        when(userRepository.save(existing)).thenAnswer(invocation -> invocation.getArgument(0));

        UserDTO dto = userService.syncAuthenticatedUser(newJwt);

        assertEquals("updated", dto.username());
        assertEquals("new@example.com", dto.email());
        verify(userRepository).save(existing);
    }

    @Test
    @DisplayName("returns existing user without saving when nothing changes")
    void returnsExistingWithoutSave() {
        Jwt jwt = JwtTestUtils.jwt("kc-1", "username", "user@example.com", "First", "Last");
        User existing = User.fromJwt(jwt);

        when(userRepository.findByKeycloakId("kc-1")).thenReturn(Optional.of(existing));

        UserDTO dto = userService.syncAuthenticatedUser(jwt);

        assertEquals("username", dto.username());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("throws UserAuthenticationException when JWT lacks subject")
    void missingSubjectThrows() {
        Jwt jwt = JwtTestUtils.jwt(builder -> builder.claim("email", "user@example.com"));

        UserAuthenticationException exception = assertThrows(UserAuthenticationException.class,
                () -> userService.syncAuthenticatedUser(jwt));

        assertEquals("JWT missing 'sub' claim", exception.getMessage());
        verifyNoInteractions(userRepository);
    }
}