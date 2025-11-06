package cybertel.fieldproject.backend.services;

import cybertel.fieldproject.backend.DTOs.NotificationDTO;
import cybertel.fieldproject.backend.entities.*;
import cybertel.fieldproject.backend.events.DangerNotificationEvent;
import cybertel.fieldproject.backend.repositories.FarmSensorRepository;
import cybertel.fieldproject.backend.repositories.NotificationRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;


/**
 * Service layer for managing {@link Notification} entities.
 * Handles notification creation, retrieval, and ownership validation.
 * Also triggers email alerts when sensor readings exceed critical thresholds.
 */
@Service
@Transactional
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final ApplicationEventPublisher publisher;
    private final FarmSensorRepository farmSensorRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            ApplicationEventPublisher publisher,
            FarmSensorRepository farmSensorRepository
    ) {
        this.notificationRepository = notificationRepository;
        this.publisher = publisher;
        this.farmSensorRepository = farmSensorRepository;
    }

    /**
     * Evaluates the latest measurement and creates a new notification if severity changes.
     * Sends an alert email for critical (DANGER) conditions.
     *
     * @param measure the measurement to evaluate and persist notifications for
     */
    public void verifyNotificationStatus(Measure measure) {
        try {
            SoilSensorType sensorType = measure.getMeasurementType().getSensorType();
            double value = measure.getValue().doubleValue();
            Optional<Notification> last = notificationRepository
                    .findTop1ByTitleStartingWithAndSensorOrderByTimestampDesc(
                            measure.getMeasurementType().getName(),
                            measure.getSensor()
                    );
            Notification notification = Notification.evaluate(sensorType, value);
            boolean shouldCreate = last.map(n -> n.getSeverity() != notification.getSeverity()).orElse(true);
            if (!shouldCreate) return;
            notification.setSensor(measure.getSensor());
            notificationRepository.save(notification);
            sendEmailNotification(notification, sensorType);
        } catch (Exception e) {
            System.err.println("Notification creation failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Sends an email alert when a DANGER-level notification is created.
     * Retrieves user email through the related farm-sensor assignment.
     *
     * @param notification the notification to process
     * @param sensorType type of the sensor that triggered the alert
     */
    private void sendEmailNotification(Notification notification, SoilSensorType sensorType) {
        FarmSensor fs = farmSensorRepository
                .findBySensor(notification.getSensor())
                .orElseThrow(() -> new RuntimeException("Farm sensor not found"));

        String userEmail = fs.getFarm().getUser().getEmail();

        if(notification.getSeverity() == NotificationSeverity.DANGER) {
            publisher.publishEvent(
                    new DangerNotificationEvent(
                            this,
                            userEmail,
                            fs.getSensorName(),
                            sensorType.getLabel()
                    )
            );
        }
    }

    /**
     * Retrieves all notifications for a specific sensor owned by the authenticated user.
     *
     * @param sensorUuid sensor identifier
     * @param keycloakUserId authenticated user's Keycloak ID
     * @return list of {@link NotificationDTO} linked to the sensor
     */
    @Transactional(readOnly = true)
    public List<NotificationDTO> getNotificationsForSensor(UUID sensorUuid, String keycloakUserId) {

        farmSensorRepository.findBySensor_SensorUuidAndFarm_User_KeycloakId(sensorUuid, keycloakUserId)
                .orElseThrow(() -> new AccessDeniedException("Sensor not found or not owned by this user"));

        return notificationRepository.findAllBySensor(sensorUuid)
                .stream()
                .map(Notification::toNotificationDTO)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves all notifications for the authenticated user across all owned farms and sensors.
     *
     * @param keycloakUserId authenticated user's Keycloak ID
     * @return list of {@link NotificationDTO} belonging to the user
     */
    @Transactional(readOnly = true)
    public List<NotificationDTO> getNotificationsForUser(String keycloakUserId) {
        return notificationRepository.findAllByUser(keycloakUserId)
                .stream()
                .map(Notification::toNotificationDTO)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves all notifications associated with a specific farm.
     * Ensures that the farm belongs to the authenticated user.
     *
     * @param farmUuid unique identifier of the farm
     * @param keycloakUserId authenticated user's Keycloak ID
     * @return list of {@link NotificationDTO} for the specified farm
     */
    @Transactional(readOnly = true)
    public List<NotificationDTO> getNotificationsForFarm(UUID farmUuid, String keycloakUserId) {
        boolean hasAccess = farmSensorRepository.existsByFarm_FarmUuidAndFarm_User_KeycloakId(farmUuid, keycloakUserId);
        if (!hasAccess) {
            throw new AccessDeniedException("You do not have access to this farm's notifications");
        }

        return notificationRepository.findAllByFarm(farmUuid)
                .stream()
                .map(Notification::toNotificationDTO)
                .collect(Collectors.toList());
    }

    /**
     * Marks a notification as read if it belongs to the authenticated user.
     *
     * @param notificationDid notification identifier
     * @param keycloakUserId authenticated user's Keycloak ID
     */
    @Transactional
    public void markAsRead(UUID notificationDid, String keycloakUserId) {
        Notification notification = notificationRepository.findAll()
                .stream()
                .filter(n -> n.getNotificationDid().equals(notificationDid))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Notification not found"));

        boolean owned = farmSensorRepository.existsBySensorAndFarm_User_KeycloakId(notification.getSensor(), keycloakUserId);
        if (!owned) {
            throw new AccessDeniedException("You do not have access to this notification");
        }

        notification.setRead(true);
        notificationRepository.save(notification);
    }

    public List<NotificationDTO> getUnreadNotificationsForUser(String keycloakUserId) {
        return notificationRepository.findByUserIdAndIsReadFalse(keycloakUserId)
                .stream()
                .map(Notification::toNotificationDTO)
                .toList();
    }




}
