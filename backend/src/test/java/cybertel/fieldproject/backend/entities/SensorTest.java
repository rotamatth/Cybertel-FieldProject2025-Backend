package cybertel.fieldproject.backend.entities;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link Sensor} entity lifecycle behavior.
 * Ensures that JPA lifecycle methods such as @PrePersist
 * correctly initialize immutable fields.
 */
@DisplayName("Sensor entity – lifecycle hooks")
class SensorTest {

    private static Sensor newSensor() {
        return new Sensor(
                "SER-123",
                "Model X",
                true,
                BigDecimal.valueOf(12.3456789),
                BigDecimal.valueOf(-98.7654321)
        );
    }

    @Test
    @DisplayName("@PrePersist populates UUID and createdAt when missing")
    void onCreatePopulatesUuidAndTimestamp() {
        Sensor sensor = newSensor();

        // Precondition
        assertNull(sensor.getSensorUuid());
        assertNull(sensor.getCreatedAt());

        sensor.onCreate();

        assertNotNull(sensor.getSensorUuid(), "sensorUuid should be generated");
        assertNotNull(sensor.getCreatedAt(), "createdAt should be generated");
    }

    @Test
    @DisplayName("@PrePersist does not overwrite existing immutable values")
    void onCreateDoesNotOverwriteExistingValues() {
        Sensor sensor = newSensor();
        sensor.onCreate();

        UUID uuidBefore = sensor.getSensorUuid();
        LocalDateTime createdBefore = sensor.getCreatedAt();

        // Trigger again to simulate duplicate persistence
        sensor.onCreate();

        assertEquals(uuidBefore, sensor.getSensorUuid(), "sensorUuid must remain stable");
        assertEquals(createdBefore, sensor.getCreatedAt(), "createdAt must remain stable");
    }
}