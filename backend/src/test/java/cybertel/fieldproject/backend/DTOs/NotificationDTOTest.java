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
 * Unit tests for {@link NotificationDTO} and the static
 * mapping method {@link Notification#toNotificationDTO(Notification)}.
 */
class NotificationDTOTest {

    /**
     * Ensures that a valid {@link Notification} with an associated {@link Sensor}
     * is correctly converted to a {@link NotificationDTO}, including all fields
     * from both entities.
     */
    @Test
    @DisplayName("toNotificationDTO() – maps all fields when sensor is present")
    void toNotificationDTO_withSensor_returnsMappedDTO() {
        // Arrange
        Sensor sensor = new Sensor();
        sensor.setSerialNumber("SERIAL-123");

        Notification notification = new Notification(
                NotificationSeverity.WARNING,
                "Low Battery",
                "The battery level is low."
        );
        notification.setNotificationDid(UUID.randomUUID());
        notification.setTimestamp(LocalDateTime.now());
        notification.setSensor(sensor);

        // Act
        NotificationDTO dto = Notification.toNotificationDTO(notification);

        // Assert
        assertThat(dto).isNotNull();
        assertThat(dto.notificationDid()).isEqualTo(notification.getNotificationDid());
        assertThat(dto.sensorSerial()).isEqualTo("SERIAL-123");
        assertThat(dto.severity()).isEqualTo(NotificationSeverity.WARNING);
        assertThat(dto.title()).isEqualTo("Low Battery");
        assertThat(dto.content()).isEqualTo("The battery level is low.");
        assertThat(dto.read()).isEqualTo(notification.isRead());
        assertThat(dto.timestamp()).isEqualTo(notification.getTimestamp());
    }

    /**
     * Ensures that the DTO correctly handles notifications without an associated sensor.
     */
    @Test
    @DisplayName("toNotificationDTO() – returns DTO with null sensorSerial when sensor is null")
    void toNotificationDTO_withoutSensor_sensorSerialIsNull() {
        // Arrange
        Notification notification = new Notification(
                NotificationSeverity.SUCCESS,
                "OK",
                "All good."
        );
        notification.setNotificationDid(UUID.randomUUID());
        notification.setTimestamp(LocalDateTime.now());
        notification.setSensor(null);

        // Act
        NotificationDTO dto = Notification.toNotificationDTO(notification);

        // Assert
        assertThat(dto).isNotNull();
        assertThat(dto.sensorSerial()).isNull();
    }

    /**
     * Ensures that null input does not cause failure and returns null safely.
     */
    @Test
    @DisplayName("toNotificationDTO() – returns null when input notification is null")
    void toNotificationDTO_nullInput_returnsNull() {
        // Act + Assert
        assertThat(Notification.toNotificationDTO(null)).isNull();
    }
}