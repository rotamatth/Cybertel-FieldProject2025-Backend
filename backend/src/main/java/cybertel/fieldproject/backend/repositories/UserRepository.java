package cybertel.fieldproject.backend.repositories;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import cybertel.fieldproject.backend.entities.User;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for managing {@link User} entities.
 * Extends {@link JpaRepository} to provide CRUD operations and
 * custom query methods for users synchronized with Keycloak.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Finds a user by their unique Keycloak identifier.
     *
     * @param keycloakId the Keycloak "sub" claim identifying the user
     * @return an {@link Optional} containing the {@link User} if found, or empty if not found
     */
    Optional<User> findByKeycloakId(String keycloakId);

}