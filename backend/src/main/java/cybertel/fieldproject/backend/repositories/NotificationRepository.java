package cybertel.fieldproject.backend.repositories;

import cybertel.fieldproject.backend.DTOs.NotificationDTO;
import cybertel.fieldproject.backend.entities.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for managing {@link Notification} entities.
 * Provides query methods for retrieving notifications by sensor, user, or farm.
 */
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    /**
     * Retrieves the most recent notification for a given sensor and measurement type.
     * Used to detect changes in severity before creating new notifications.
     *
     * @param label measurement type name (e.g. "temperature")
     * @param sensor sensor entity
     * @return the latest matching {@link Notification}, if present
     */
    Optional<Notification> findTop1ByTitleStartingWithAndSensorOrderByTimestampDesc(String label, cybertel.fieldproject.backend.entities.Sensor sensor);

    /**
     * Retrieves all notifications associated with a specific sensor, ordered by timestamp descending.
     *
     * @param sensorUuid unique identifier of the sensor
     * @return list of {@link Notification} linked to the given sensor
     */
    @Query("""
        SELECT new cybertel.fieldproject.backend.DTOs.NotificationDTO(
            n.notificationDid,
            fs.sensorName,
            s.serialNumber,
            n.severity,
            n.title,
            n.content,
            n.read,
            n.timestamp
        ) FROM Notification n
        JOIN n.sensor s
        JOIN FarmSensor fs ON fs.sensor = s
        WHERE s.sensorUuid = :sensorUuid
        ORDER BY n.timestamp DESC
    """)
    List<NotificationDTO> findAllBySensor(@Param("sensorUuid") UUID sensorUuid);

    /**
     * Retrieves all notifications belonging to sensors assigned to farms owned by a given user.
     * Uses the user's Keycloak ID for ownership validation.
     *
     * @param keycloakId Keycloak user identifier (JWT "sub" claim)
     * @return list of {@link Notification} belonging to the user
     */
    @Query("""
        SELECT new cybertel.fieldproject.backend.DTOs.NotificationDTO(
            n.notificationDid,
            fs.sensorName,
            s.serialNumber,
            n.severity,
            n.title,
            n.content,
            n.read,
            n.timestamp
        )
        FROM Notification n
        JOIN n.sensor s
        JOIN FarmSensor fs ON fs.sensor = s
        JOIN fs.farm f
        JOIN f.user u
        WHERE u.keycloakId = :keycloakId
        ORDER BY n.timestamp DESC
    """)
    List<NotificationDTO> findAllByUser(@Param("keycloakId") String keycloakId);

    /**
     * Retrieves all notifications related to sensors assigned to a specific farm.
     *
     * @param farmUuid unique identifier of the farm
     * @return list of {@link Notification} associated with the farm
     */
    @Query("""
       SELECT new cybertel.fieldproject.backend.DTOs.NotificationDTO(
            n.notificationDid,
            fs.sensorName,
            s.serialNumber,
            n.severity,
            n.title,
            n.content,
            n.read,
            n.timestamp
        ) FROM Notification n
        JOIN n.sensor s
        JOIN FarmSensor fs ON fs.sensor = s
        WHERE fs.farm.farmUuid = :farmUuid
        ORDER BY n.timestamp DESC
    """)
    List<NotificationDTO> findAllByFarm(@Param("farmUuid") UUID farmUuid);


    /**
     * Retrieves all unread notifications belonging to the specified user.

     * This query automatically filters notifications where {@code isRead = false}
     * for the given {@code userId}, using Spring Data JPA’s derived query mechanism.

     *
     * @param keycloakUserId the unique identifier of the user (typically the Keycloak "sub" claim)
     * @return a collection of unread notifications associated with the user
     */
    @Query("""
        SELECT new cybertel.fieldproject.backend.DTOs.NotificationDTO(
            n.notificationDid,
            fs.sensorName,
            s.serialNumber,
            n.severity,
            n.title,
            n.content,
            n.read,
            n.timestamp
        )
        FROM Notification n
        JOIN n.sensor s
        JOIN FarmSensor fs ON fs.sensor = s
        JOIN fs.farm f
        JOIN f.user u
        WHERE u.keycloakId = :keycloakUserId
          AND n.read = false
        ORDER BY n.timestamp DESC
    """)
    List<NotificationDTO> findByUserIdAndIsReadFalse(String keycloakUserId);
}