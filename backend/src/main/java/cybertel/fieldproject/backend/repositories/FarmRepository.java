package cybertel.fieldproject.backend.repositories;

import cybertel.fieldproject.backend.entities.Farm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Farm entities.
 * Provides methods for retrieving farms by owner and UUID.
 */
@Repository
public interface FarmRepository extends JpaRepository<Farm, Long> {

    /**
     * Finds all farms owned by a specific user.
     * @param keycloakId Keycloak user ID
     * @return List of farms owned by the user
     */
    List<Farm> findByUser_KeycloakId(String keycloakId);

    /**
     * Finds a specific farm by its UUID and the owner’s Keycloak ID.
     * Ensures ownership verification.
     * @param farmUuid farm UUID
     * @param keycloakId Keycloak user ID
     * @return Optional containing the farm if found and owned by user
     */
    Optional<Farm> findByFarmUuidAndUser_KeycloakId(UUID farmUuid, String keycloakId);
}