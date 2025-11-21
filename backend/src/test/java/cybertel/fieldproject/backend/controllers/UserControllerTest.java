package cybertel.fieldproject.backend.controllers;

import cybertel.fieldproject.backend.DTOs.UserDTO;
import cybertel.fieldproject.backend.TestFixtures;
import cybertel.fieldproject.backend.entities.User;
import cybertel.fieldproject.backend.services.UserService;
import cybertel.fieldproject.backend.support.JwtTestUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class UserControllerTest {

    private UserService userService;
    private UserController userController;

    @BeforeEach
    void setUp() {
        userService = mock(UserService.class);
        userController = new UserController(userService);
    }

    private Jwt jwtFromUser(User user) {
        return JwtTestUtils.jwt(builder -> builder
                .claim("sub", user.getKeycloakId())
                .claim("preferred_username", user.getUsername())
                .claim("email", user.getEmail())
        );
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // getAuthenticatedUser()
    // ─────────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getAuthenticatedUser() delegates to UserService and returns synchronized user")
    void getAuthenticatedUserReturnsSyncedUser() {
        // Arrange: use shared TestFixture user
        User user = TestFixtures.sampleUser();
        Jwt jwt = jwtFromUser(user);

        UserDTO synced = new UserDTO(
                user.getEmail(),
                user.getUsername(),
                user.getFirstName(),
                user.getLastName()
        );

        when(userService.syncAuthenticatedUser(jwt)).thenReturn(synced);

        // Act
        ResponseEntity<UserDTO> response = userController.getAuthenticatedUser(jwt);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().email()).isEqualTo(user.getEmail());
        assertThat(response.getBody().username()).isEqualTo(user.getUsername());
        assertThat(response.getBody().firstName()).isEqualTo(user.getFirstName());
        assertThat(response.getBody().lastName()).isEqualTo(user.getLastName());

        verify(userService).syncAuthenticatedUser(jwt);
        verifyNoMoreInteractions(userService);
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // getUserInfo()
    // ─────────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getUserInfo() builds UserDTO directly from JWT claims without touching UserService")
    void getUserInfoBuildsDtoFromJwtClaims() {
        // Arrange
        User user = TestFixtures.sampleUser();
        Jwt jwt = jwtFromUser(user);

        // Act
        ResponseEntity<UserDTO> response = userController.getUserInfo(jwt);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

        UserDTO dto = response.getBody();
        assertThat(dto).isNotNull();
        assertThat(dto.email()).isEqualTo(user.getEmail());
        assertThat(dto.username()).isEqualTo(user.getUsername());
        assertThat(dto.firstName()).isNull();  // intentionally null in controller
        assertThat(dto.lastName()).isNull();

        verifyNoInteractions(userService); // controller must NOT call service here
    }
}