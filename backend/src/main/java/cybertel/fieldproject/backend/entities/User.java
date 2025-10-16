package cybertel.fieldproject.backend.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Objects;

/**
 * Represents an authenticated user synchronized with Keycloak.
 * Stores basic identity information such as username, email, and names.
 */
@Entity
@Table(name = "users")
public class User {

    /** Auto-generated primary key (internal database ID). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Unique identifier of the user in Keycloak ("sub" claim). */
    @Column(unique = true, nullable = false)
    private String keycloakId; // the Keycloak "sub" claim

    /** Username associated with the user (Keycloak "preferred_username" claim). */
    @Column(nullable = false, length = 191)
    private String username;

    /** Email address of the user (needed for sending notifications). */
    @Column(nullable = false, length = 191)
    private String email;

    /** User’s given first_name, if available from Keycloak. */
    @Column(name = "first_name", length = 191)
    private String firstName;

    /** User’s given lat_name, if available from Keycloak. */
    @Column(name = "last_name", length = 191)
    private String lastName;

    /**
     * Protected no-args constructor required by JPA.
     * Should not be called directly in application code.
     */
    protected User() {
        // JPA only
    }

    /** Creates a new {@link User} instance with the provided details.
     *  If the username is null or blank, the Keycloak ID is used instead.
     *
     * @param keycloakId unique Keycloak identifier ("sub" claim)
     * @param username   username (optional, defaults to keycloakId)
     * @param email      email address
     * @param firstName  given name
     * @param lastName   family name
     */
    public User(String keycloakId, String username, String email, String firstName, String lastName) {
        this.keycloakId = keycloakId;
        this.username = username != null && !username.isBlank() ? username : keycloakId;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    /**
     * Builds a new {@link User} entity using claims extracted from a Keycloak JWT.
     *
     * @param jwt Keycloak-issued JSON Web Token
     * @return a new {@link User} entity populated from the token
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
     * Updates the current {@link User} entity with data from a new JWT, if values have changed.
     * Only modifies fields that differ from existing ones.
     *
     * @param jwt Keycloak-issued JSON Web Token
     * @return true if at least one field was updated; false otherwise
     * @throws IllegalArgumentException if the JWT subject does not match the stored Keycloak ID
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

    /**
     * Returns {@code value} if it is non-null and not blank, otherwise returns {@code fallback}.
     *
     * @param value    primary value
     * @param fallback fallback value
     * @return chosen value
     */
    private static String fallback(String value, String fallback) {
        return value != null && !value.isBlank() ? value : fallback;
    }

    // -------------------------------------------------------------------------
    // Getters (used for serialization and JPA access)
    // -------------------------------------------------------------------------

    /** @return the internal database ID of the user */
    public Long getId() { return id; }

    /** @return the Keycloak unique identifier ("sub" claim) */
    public String getKeycloakId() { return keycloakId; }

    /** @return the username associated with this user */
    public String getUsername() { return username; }

    /** @return the user’s email address */
    public String getEmail() { return email; }

    /** @return the user’s given name */
    public String getFirstName() { return firstName; }

    /** @return the user’s family name */
    public String getLastName() { return lastName; }

    // -------------------------------------------------------------------------
    // Setters (only for mutable fields)
    // -------------------------------------------------------------------------

    /** @param username new username to assign to the user */
    public void setUsername(String username) { this.username = username; }

    /** @param email new email address to assign to the user */
    public void setEmail(String email) { this.email = email; }

    /** @param firstName new given name to assign to the user */
    public void setFirstName(String firstName) { this.firstName = firstName; }

    /** @param lastName new family name to assign to the user */
    public void setLastName(String lastName) { this.lastName = lastName; }
}