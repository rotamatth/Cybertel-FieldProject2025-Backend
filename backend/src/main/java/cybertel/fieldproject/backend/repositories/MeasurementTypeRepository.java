package cybertel.fieldproject.backend.repositories;

import cybertel.fieldproject.backend.entities.MeasurementType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * Repository interface for managing {@link MeasurementType} entities.
 * <p>
 * Provides CRUD operations and a custom query to find measurement types by name,
 * ignoring case sensitivity.
 */
@Repository
public interface MeasurementTypeRepository extends JpaRepository<MeasurementType, Long> {

    /**
     * Finds a measurement type by its name, ignoring case.
     * Example: searching for "temperature" or "Temperature" returns the same result.
     *
     * @param name the name of the measurement type to search for
     * @return an {@link Optional} containing the found {@link MeasurementType},
     *         or empty if no match is found.
     */
    Optional<MeasurementType> findByNameIgnoreCase(String name);
}