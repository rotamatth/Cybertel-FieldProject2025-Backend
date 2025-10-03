package cybertel.fieldproject.backend.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Objects;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String keycloakId; // the Keycloak "sub" claim

    @Column(nullable = false, length = 191)
    private String username;

    @Column(length = 191)
    private String email;

    @Column(name = "first_name", length = 191)
    private String firstName;

    @Column(name = "last_name", length = 191)
    private String lastName;

    protected User() {
        // JPA only
    }

    public User(String keycloakId, String username, String email, String firstName, String lastName) {
        this.keycloakId = keycloakId;
        this.username = username != null && !username.isBlank() ? username : keycloakId;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    /**
     * Build a new User entity from a Keycloak JWT.
     * @param jwt token
     * @return user entity
     * @throws IllegalArgumentException if the JWT is missing the required 'sub' claim
     */
    public static User fromJwt(Jwt jwt) {
        String sub = jwt.getClaimAsString("sub");
        if (sub == null || sub.isBlank()) {
            throw new IllegalArgumentException("JWT is missing required 'sub' claim");
        }
        return new User(
                sub,
                fallback(jwt.getClaimAsString("preferred_username"), sub),
                jwt.getClaimAsString("email"),
                jwt.getClaimAsString("given_name"),
                jwt.getClaimAsString("family_name")
        );
    }

    /**
     * Update existing User fields from a Keycloak JWT, if changed.
     * Returns true if any fields were updated.
     */
    public boolean updateFromJwt(Jwt jwt) {
        String jwtSub = jwt.getClaimAsString("sub");
        if (jwtSub != null && !Objects.equals(jwtSub, this.keycloakId)) {
            throw new IllegalArgumentException("JWT subject does not match persisted keycloakId");
        }

        boolean updated = false;

        String newUsername = fallback(jwt.getClaimAsString("preferred_username"), this.username);
        if (!Objects.equals(this.username, newUsername)) {
            this.username = newUsername;
            updated = true;
        }

        String newEmail = jwt.getClaimAsString("email");
        if (!Objects.equals(this.email, newEmail)) {
            this.email = newEmail;
            updated = true;
        }

        String newFirstName = jwt.getClaimAsString("given_name");
        if (!Objects.equals(this.firstName, newFirstName)) {
            this.firstName = newFirstName;
            updated = true;
        }

        String newLastName = jwt.getClaimAsString("family_name");
        if (!Objects.equals(this.lastName, newLastName)) {
            this.lastName = newLastName;
            updated = true;
        }

        return updated;
    }

    private static String fallback(String value, String fallback) {
        return value != null && !value.isBlank() ? value : fallback;
    }

    // --- Getters ---
    public Long getId() { return id; }

    public String getKeycloakId() { return keycloakId; }

    public String getUsername() { return username; }

    public String getEmail() { return email; }

    public String getFirstName() { return firstName; }

    public String getLastName() { return lastName; }

    // --- Setters ---
    public void setKeycloakId(String keycloakId) { this.keycloakId = keycloakId; }

    public void setUsername(String username) { this.username = username; }

    public void setEmail(String email) { this.email = email; }

    public void setFirstName(String firstName) { this.firstName = firstName; }

    public void setLastName(String lastName) { this.lastName = lastName; }
}