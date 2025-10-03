package cybertel.fieldproject.backend.entities;

import org.springframework.security.oauth2.jwt.Jwt;
import java.util.Optional;

public class User {

    private String username;
    private String email;

    public User() { }

    public User(String username, String email) {
        this.username = username;
        this.email = email;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    /**
     * Factory to create a User from a validated Jwt.
     * Note: do NOT extract password from jwt (it should not be there).
     * @param jwt token
     */
    public static User fromJwt(Jwt jwt) {
        // Common claim names: "sub", "preferred_username", "email"
        String username = Optional.ofNullable(jwt.getClaimAsString("preferred_username"))
                .orElse(jwt.getClaimAsString("sub"));

        String email = jwt.getClaimAsString("email");
        return new User(username, email);
    }
}