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

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /*
    * Endpoint to get the authenticated user information
    * @param jwt
    * @return user info
    *
    * */
    @GetMapping("/me")
    public ResponseEntity<UserDTO> getAuthenticatedUser(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(userService.syncAuthenticatedUser(jwt));
    }

    /*
    * Endpoint to get all users
    * @return list of users
    *
    * */
    @GetMapping
    public List<UserDTO> listUsers() {
        return userService.findAllUsers();
    }

    /*
    * Endpoint to get a specific user
    * @param id
    * @return user info*/
    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getUser(@PathVariable Long id) {
        return userService.findById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + id));
    }

    /*
    Root to get information form the token JWT sent from keycloak
    @param jwt
    @return user info
     */
    @GetMapping("/me/details")
    public ResponseEntity<UserDTO> getUserInfo(@AuthenticationPrincipal Jwt jwt) {
        String keycloakId = jwt.getClaim("sub");
        String username = jwt.getClaim("preferred_username");
        String email = jwt.getClaim("email");

        UserDTO dto = new UserDTO(
                null,                     // id (unknown at this point)
                keycloakId,
                email,
                username,
                null,               // firstName
                null                         // lastName
        );

        return ResponseEntity.ok(dto);
    }


}
