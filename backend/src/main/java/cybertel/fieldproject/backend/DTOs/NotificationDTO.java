package cybertel.fieldproject.backend.DTOs;

import cybertel.fieldproject.backend.entities.NotificationSeverity;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Immutable DTO representing a notification sent when a measurement exceeds safe thresholds.
 * Used for communication between the MQTT bridge, REST controllers, and backend services.
 */
public record NotificationDTO(
        UUID notificationDid,
        String sensorName,
        String sensorSerial,
        NotificationSeverity severity,
        String title,
        String content,
        boolean read,
        LocalDateTime timestamp
) {}