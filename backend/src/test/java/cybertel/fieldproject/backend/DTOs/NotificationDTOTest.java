package cybertel.fieldproject.backend.DTOs;

import cybertel.fieldproject.backend.entities.Notification;
import cybertel.fieldproject.backend.entities.NotificationSeverity;
import cybertel.fieldproject.backend.entities.Sensor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link NotificationDTO} conversion logic.
 * Ensures proper field mapping from {@link Notification} entities,
 * with and without associated {@link Sensor}.
 */
@DisplayName("NotificationDTO – mapping tests")
class NotificationDTOTest {

    @Test
    @DisplayName("Maps all fields correctly when sensor is present")
    void toNotificationDTOIncludesSensorDetailsWhenPresent() {
        Sensor sensor = new Sensor("serial-123", "model", true, null, null);
        sensor.onCreate();

        Notification notification =
                new Notification(NotificationSeverity.WARNING, "title", "content");
        UUID did = UUID.randomUUID();
        LocalDateTime timestamp = LocalDateTime.now();

        notification.setNotificationDid(did);
        notification.setTimestamp(timestamp);
        notification.setRead(true);
        notification.setSensor(sensor);

        NotificationDTO dto = Notification.toNotificationDTO(notification, null);

        assertThat(dto.notificationDid()).isEqualTo(did);
        assertThat(dto.sensorUuid()).isEqualTo(sensor.getSensorUuid());
        assertThat(dto.sensorSerial()).isEqualTo(sensor.getSerialNumber());
        assertThat(dto.severity()).isEqualTo(NotificationSeverity.WARNING);
        assertThat(dto.title()).isEqualTo("title");
        assertThat(dto.content()).isEqualTo("content");
        assertThat(dto.read()).isTrue();
        assertThat(dto.timestamp()).isEqualTo(timestamp);
    }

    @Test
    @DisplayName("Handles notifications with no sensor (null-safe)")
    void toNotificationDTONullsSensorFieldsWhenMissing() {
        Notification notification =
                new Notification(NotificationSeverity.SUCCESS, "title", "content");

        NotificationDTO dto = Notification.toNotificationDTO(notification, null);

        assertThat(dto.sensorUuid()).isNull();
        assertThat(dto.sensorSerial()).isNull();
        assertThat(dto.severity()).isEqualTo(NotificationSeverity.SUCCESS);
        assertThat(dto.title()).isEqualTo("title");
        assertThat(dto.content()).isEqualTo("content");
    }

    @Test
    @DisplayName("Returns null when input Notification is null")
    void toNotificationDTOReturnsNullForNullInput() {
        assertThat(Notification.toNotificationDTO(null, null)).isNull();
    }
}