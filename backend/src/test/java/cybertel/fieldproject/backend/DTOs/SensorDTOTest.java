package cybertel.fieldproject.backend.DTOs;

import cybertel.fieldproject.backend.entities.NotificationSeverity;
import cybertel.fieldproject.backend.entities.Sensor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Unit tests for {@link SensorDTO} including the mapping methods
 * {@link SensorDTO#fromEntity(Sensor, String, NotificationSeverity)},
 * {@link SensorDTO#toNewEntity(SensorDTO)}, and
 * {@link SensorDTO#applyToEntity(Sensor, SensorDTO)}.
 */
class SensorDTOTest {

    /**
     * Verifies that calling fromEntity() with a null Sensor returns null
     * without throwing exceptions.
     */
    @Test
    @DisplayName("fromEntity() – returns null when sensor is null")
    void fromEntity_nullSensor_returnsNull() {
        assertNull(SensorDTO.fromEntity(null, null, null));
    }

    /**
     * Ensures that all fields are correctly mapped from a Sensor entity
     * into a SensorDTO when valid data is provided.
     */
    @Test
    @DisplayName("fromEntity() – correctly maps all entity fields into DTO")
    void fromEntity_validSensor_mapsFieldsCorrectly() {
        // Arrange
        Sensor sensor = new Sensor("SER-1", "Model-X", true,
                new BigDecimal("10.5"), new BigDecimal("20.5"));
        sensor.setSensorUuid(UUID.randomUUID());
        sensor.setCreatedAt(LocalDateTime.now());

        // Act
        SensorDTO dto = SensorDTO.fromEntity(sensor, "Display Name", NotificationSeverity.SUCCESS);

        // Assert
        assertThat(dto.sensorUuid()).isEqualTo(sensor.getSensorUuid());
        assertThat(dto.serialNumber()).isEqualTo("SER-1");
        assertThat(dto.name()).isEqualTo("Display Name");
        assertThat(dto.severity()).isEqualTo(NotificationSeverity.SUCCESS);
        assertThat(dto.model()).isEqualTo("Model-X");
        assertThat(dto.active()).isTrue();
        assertThat(dto.latitude()).isEqualByComparingTo("10.5");
        assertThat(dto.longitude()).isEqualByComparingTo("20.5");
        assertThat(dto.createdAt()).isEqualTo(sensor.getCreatedAt());
    }

    /**
     * Ensures that creating a new Sensor entity from a SensorDTO
     * via toNewEntity() copies all relevant fields.
     */
    @Test
    @DisplayName("toNewEntity() – correctly maps DTO into new Sensor entity")
    void toNewEntity_validDTO_createsSensorCorrectly() {
        // Arrange
        SensorDTO dto = new SensorDTO(
                null,
                "SER-2",
                "Display Name",
                NotificationSeverity.WARNING,
                "Model-Y",
                false,
                new BigDecimal("30.0"),
                new BigDecimal("40.0"),
                LocalDateTime.now()
        );

        // Act
        Sensor sensor = SensorDTO.toNewEntity(dto);

        // Assert
        assertThat(sensor.getSerialNumber()).isEqualTo("SER-2");
        assertThat(sensor.getModel()).isEqualTo("Model-Y");
        assertThat(sensor.isActive()).isFalse();
        assertThat(sensor.getLatitude()).isEqualByComparingTo("30.0");
        assertThat(sensor.getLongitude()).isEqualByComparingTo("40.0");
    }

    /**
     * Ensures that applyToEntity() updates only the mutable fields of the
     * Sensor entity while keeping immutable fields like sensorUuid,
     * serialNumber, and createdAt unchanged.
     */
    @Test
    @DisplayName("applyToEntity() – updates only mutable fields and preserves immutable ones")
    void applyToEntity_updatesOnlyAllowedFields() {
        // Arrange
        Sensor existing = new Sensor("SER-3", "OldModel", false,
                new BigDecimal("1"), new BigDecimal("1"));
        UUID originalUuid = UUID.randomUUID();
        LocalDateTime creationTime = LocalDateTime.now().minusDays(3);

        existing.setSensorUuid(originalUuid);
        existing.setCreatedAt(creationTime);

        SensorDTO updates = new SensorDTO(
                UUID.randomUUID(),              // should NOT overwrite entity UUID
                "NEW-SERIAL",                   // should NOT overwrite entity serial number
                "NewName",                      // ignored (name belongs to FarmSensor)
                NotificationSeverity.WARNING,   // ignored, not part of entity
                "NewModel",                     // SHOULD update model
                true,                           // SHOULD update active
                new BigDecimal("9.9"),     // SHOULD update latitude
                new BigDecimal("8.8"),     // SHOULD update longitude
                LocalDateTime.now()             // should NOT overwrite createdAt
        );

        // Act
        SensorDTO.applyToEntity(existing, updates);

        // Assert – Immutable fields remain unchanged
        assertThat(existing.getSensorUuid()).isEqualTo(originalUuid);
        assertThat(existing.getSerialNumber()).isEqualTo("SER-3");
        assertThat(existing.getCreatedAt()).isEqualTo(creationTime);

        // Assert – Mutable fields are updated
        assertThat(existing.getModel()).isEqualTo("NewModel");
        assertThat(existing.isActive()).isTrue();
        assertThat(existing.getLatitude()).isEqualByComparingTo("9.9");
        assertThat(existing.getLongitude()).isEqualByComparingTo("8.8");
    }
}