package cybertel.fieldproject.backend.controllers;

import cybertel.fieldproject.backend.DTOs.UserDTO;
import cybertel.fieldproject.backend.services.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    /**
     * Constructs a new UserController with the given UserService.
     * @param userService service for user management and synchronization
     */
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Retrieves the authenticated user and ensures synchronization with the local database.
     * The Keycloak-issued JWT is used to identify the user and update their record if needed.
     *
     * @param jwt JSON Web Token of the authenticated user
     * @return the synchronized user information as a {@link UserDTO}
     */
    @GetMapping("/me")
    public ResponseEntity<UserDTO> getAuthenticatedUser(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(userService.syncAuthenticatedUser(jwt));
    }

    /**
     * Returns the basic details of the authenticated user extracted directly from the JWT.
     * This endpoint does not query the database.
     *
     * @param jwt JSON Web Token of the authenticated user
     * @return a {@link UserDTO} containing the username and email from the token
     */
    @GetMapping("/me/details")
    public ResponseEntity<UserDTO> getUserInfo(@AuthenticationPrincipal Jwt jwt) {
        String keycloakId = jwt.getClaim("sub");
        String username = jwt.getClaim("preferred_username");
        String email = jwt.getClaim("email");

        UserDTO dto = new UserDTO(
                email,
                username,
                null,               // firstName
                null                         // lastName
        );
        return ResponseEntity.ok(dto);
    }
}
