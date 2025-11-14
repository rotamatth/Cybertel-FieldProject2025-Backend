package cybertel.fieldproject.backend.repositories;

import cybertel.fieldproject.backend.DTOs.PinPointDTO;
import cybertel.fieldproject.backend.DTOs.SensorDTO;
import cybertel.fieldproject.backend.entities.Farm;
import cybertel.fieldproject.backend.entities.Sensor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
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


    /**
     * Check that the userid and the sensor uuid match to the authenticated user.
     * @param sensorSerial Serial number of the sensor
     * @param keycloakId Keycloak ID of the user
     * @return Optional containing the found Sensor or empty if not found
     * */
    @Query("""
    SELECT s
    FROM Sensor s
    JOIN FarmSensor fs ON fs.sensor.serialNumber = s.serialNumber
    JOIN Farm f ON f.id = fs.farm.id
    JOIN User u ON u.id = f.user.id
    WHERE s.serialNumber = :sensorSerial
      AND u.keycloakId = :keycloakId
    """)
    Optional<Sensor> findBySensorSerialAndUserId(String sensorSerial, String keycloakId);


    /**
     * Retrieves all sensors linked to a given farm, filtered by the owner's Keycloak ID.
     * Returns a list of SensorDTO projections including name, severity, and location data.
     *
     * @param farmUuid the farm identifier
     * @param keycloakId the owner's Keycloak subject ID
     * @return an Optional containing the list of SensorDTOs
     */
    @Query("""
    SELECT new cybertel.fieldproject.backend.DTOs.SensorDTO(
        s.sensorUuid,
        s.serialNumber,
        fs.sensorName,
        (
             SELECT MAX(n2.severity)
             FROM Notification n2
             WHERE n2.sensor = s
        ),
        s.model,
        s.active,
        s.latitude,
        s.longitude,
        s.createdAt
    )
    FROM Sensor s
    JOIN FarmSensor fs ON fs.sensor.serialNumber = s.serialNumber
    JOIN Farm f ON f.id = fs.farm.id
    JOIN User u ON u.id = f.user.id
    WHERE f.farmUuid = :farmUuid
    AND u.keycloakId = :keycloakId
    """)
    Optional<List<SensorDTO>> findAllByFarmUuid(UUID farmUuid, String keycloakId);


    /**
     * Retrieves all sensors linked to farms owned by the authenticated user
     * and returns them as PinPointDTO objects.

     * The resulting PinPointDTOs are used to display sensor positions, statuses,
     * and associated farm information on the map.
     *
     * @param keycloakId the Keycloak ID of the user whose sensors should be retrieved
     * @return an Optional containing a list of PinPointDTOs for all sensors owned by the user
     */
    @Query("""
    SELECT new cybertel.fieldproject.backend.DTOs.PinPointDTO(
            MAX(n.severity),
            s.serialNumber,
            fs.sensorName,
            s.latitude,
            s.longitude,
            MAX(m.recordedAt),
            f.farmUuid,
            f.latitude,
            f.longitude,
            f.farmName
    )
        FROM Sensor s
        JOIN FarmSensor fs ON fs.sensor.serialNumber = s.serialNumber
        JOIN Farm f ON f.id = fs.farm.id
        JOIN User u ON u.id = f.user.id
        LEFT JOIN Notification n ON n.sensor = s
        LEFT JOIN Measure m ON m.sensor = s
        WHERE u.keycloakId = :keycloakId
        GROUP BY s.serialNumber, fs.sensorName, s.latitude, s.longitude, f.farmUuid, f.latitude, f.longitude, f.farmName
    """)
    Optional<List<PinPointDTO>> findAllByUserId(String keycloakId);
}