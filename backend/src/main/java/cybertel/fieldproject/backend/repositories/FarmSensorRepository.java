package cybertel.fieldproject.backend.repositories;

import cybertel.fieldproject.backend.entities.Farm;
import cybertel.fieldproject.backend.entities.FarmSensor;
import cybertel.fieldproject.backend.entities.Sensor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for managing FarmSensor entities.
 *
 * Handles database operations for the association between farms and sensors.
 * Ensures each sensor can only be assigned to one farm at a time.
 */
@Repository
public interface FarmSensorRepository extends JpaRepository<FarmSensor, Long> {

    /**
     * Retrieves an assignment by its globally unique UUID.
     *
     * @param farmSensorUuid unique UUID of the farm-sensor assignment
     * @return Optional containing the FarmSensor if found, or empty otherwise
     */
    Optional<FarmSensor> findByFarmSensorUuid(UUID farmSensorUuid);

    /**
     * Retrieves all FarmSensor assignments linked to a specific farm.
     *
     * @param farm Farm entity
     * @return List of FarmSensor entities associated with the given farm
     */
    List<FarmSensor> findByFarm(Farm farm);

    /**
     * Retrieves the FarmSensor assignment for a given sensor, if any.
     *
     * @param sensor Sensor entity
     * @return Optional containing the assignment or empty if not assigned
     */
    Optional<FarmSensor> findBySensor(Sensor sensor);

    /**
     * Checks whether a given sensor is already assigned to a farm.
     *
     * @param sensor Sensor entity
     * @return true if the sensor is already assigned, false otherwise
     */
    boolean existsBySensor(Sensor sensor);
}