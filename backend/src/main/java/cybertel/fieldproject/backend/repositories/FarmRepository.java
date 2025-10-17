package cybertel.fieldproject.backend.repositories;
import cybertel.fieldproject.backend.entities.Farm;
import cybertel.fieldproject.backend.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FarmRepository extends JpaRepository<Farm, Long> {
    /**
     * Find all farms belonging to a given user.
     * @param user User entity
     * @return list of farms
     * */
    List<Farm> findByUser(User user);

    /**
     * Find a farm by its UUID.
     * @param farmUuid UUID of the farm
     * @return Farm entity
     * */
    Optional<Farm> findByFarmUuid(UUID farmUuid);

    /**
     * Check if a farm with a given name already exists for a given user.
     * @param user User entity
     * @param name Name of the farm
     * @return true if a farm with the given name already exists for the given user, false otherwise
     * */
    boolean existsByUserAndFarmName(User user, String name);

    /**
     * Finds a farm by its UUID and the Keycloak ID of its owner.
     *
     * @param farmUuid the UUID of the farm
     * @param keycloakId the Keycloak ID of the user who owns the farm
     * @return an {@link Optional} containing the {@link Farm} if found, or empty if not found
     */
    Optional<Farm> findByFarmUuidAndUser_KeycloakId(UUID farmUuid, String keycloakId);

    /**
     * Checks whether a farm with the given name already exists for a user
     * identified by their Keycloak ID.
     *
     * @param keycloakId the Keycloak ID of the user
     * @param name the name of the farm
     * @return {@code true} if a farm with the given name exists for this user; {@code false} otherwise
     */
    boolean existsByUser_KeycloakIdAndFarmName(String keycloakId, String name);
}