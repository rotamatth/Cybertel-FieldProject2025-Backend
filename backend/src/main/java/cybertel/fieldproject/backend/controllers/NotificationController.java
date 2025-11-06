package cybertel.fieldproject.backend.controllers;

import cybertel.fieldproject.backend.DTOs.NotificationDTO;
import cybertel.fieldproject.backend.services.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for managing sensor notifications.
 * Provides endpoints to retrieve and update notifications related to farms and sensors.
 */
@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /**
     * Marks a specific notification as read.
     * Requires the notification to belong to a farm owned by the authenticated user.
     *
     * @param notificationDid unique identifier of the notification
     * @param jwt current authenticated user's JWT
     * @return 204 NO CONTENT if successfully marked as read
     */
    @PatchMapping("/{notificationDid}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable UUID notificationDid, @AuthenticationPrincipal Jwt jwt) {
        String keycloakUserId = jwt.getClaimAsString("sub");
        notificationService.markAsRead(notificationDid, keycloakUserId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Retrieves all notifications associated with a specific sensor.
     * Only accessible if the sensor belongs to the authenticated user.
     *
     * @param sensorUuid unique identifier of the sensor
     * @param jwt current authenticated user's JWT
     * @return list of {@link NotificationDTO} representing sensor notifications
     */

    @GetMapping("/sensors/{sensorUuid}")
    public ResponseEntity<List<NotificationDTO>> getNotificationsForSensor(@PathVariable UUID sensorUuid, @AuthenticationPrincipal Jwt jwt) {
        String keycloakUserId = jwt.getClaimAsString("sub");
        List<NotificationDTO> list = notificationService.getNotificationsForSensor(sensorUuid, keycloakUserId);
        return ResponseEntity.ok(list);
    }

    /**
     * Retrieves notifications for the authenticated user.
     * Can optionally be filtered to show only unread notifications.
     * Example:
     * GET /notifications/me?unread=true
     *
     * @param unread if true, only return unread notifications
     * @param jwt current authenticated user's JWT
     * @return list of {@link NotificationDTO} belonging to the user
     */
    @GetMapping("/me")
    public ResponseEntity<List<NotificationDTO>> getNotificationsForUser(@RequestParam(name = "unread", defaultValue = "false") boolean unread, @AuthenticationPrincipal Jwt jwt) {

        String keycloakUserId = jwt.getClaimAsString("sub");
        List<NotificationDTO> list = unread
                ? notificationService.getUnreadNotificationsForUser(keycloakUserId)
                : notificationService.getNotificationsForUser(keycloakUserId);

        return ResponseEntity.ok(list);
    }

    /**
     * Retrieves all notifications associated with a specific farm.
     * Only accessible if the farm belongs to the authenticated user.
     *
     * @param farmUuid unique identifier of the farm
     * @param jwt current authenticated user's JWT
     * @return list of {@link NotificationDTO} representing farm notifications
     */
    @GetMapping("/farms/{farmUuid}")
    public ResponseEntity<List<NotificationDTO>> getNotificationsForFarm(@PathVariable UUID farmUuid, @AuthenticationPrincipal Jwt jwt) {
        String keycloakUserId = jwt.getClaimAsString("sub");
        List<NotificationDTO> list = notificationService.getNotificationsForFarm(farmUuid, keycloakUserId);
        return ResponseEntity.ok(list);
    }

}