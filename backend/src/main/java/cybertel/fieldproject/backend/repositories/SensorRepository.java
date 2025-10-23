package cybertel.fieldproject.backend.repositories;

import cybertel.fieldproject.backend.entities.Sensor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;


/**
 * Repository interface for managing Sensor entities in the database.

 * Extends JpaRepository to provide built-in CRUD operations and defines
 * additional query methods based on serial number.
 */
@Repository
public interface SensorRepository extends JpaRepository<Sensor, UUID> {

    /**
     * Checks whether a sensor with the given serial number already exists.
     *
     * @param serialNumber the serial number to check
     * @return true if a sensor with this serial number exists, false otherwise
     */
    boolean existsBySerialNumber(String serialNumber);

    /**
     * Finds a sensor by its unique serial number.
     *
     * @param serialNumber the serial number of the sensor
     * @return Optional containing the found Sensor or empty if not found
     */
    Optional<Sensor> findBySerialNumber(String serialNumber);

    /**
     * Finds a sensor by its unique UUID identifier.
     *
     * @param sensorUuid the UUID of the sensor
     * @return Optional containing the found Sensor or empty if not found
     */
    Optional<Sensor> findBySensorUuid(UUID sensorUuid);
}