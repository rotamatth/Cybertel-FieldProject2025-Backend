package cybertel.fieldproject.backend.DTOs;

import cybertel.fieldproject.backend.entities.Sensor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link SensorDTO} entity-to-DTO conversion helpers.
 */
@DisplayName("SensorDTO – mapping helpers")
class SensorDTOTest {

    private static Sensor sensorEntity() {
        Sensor sensor = new Sensor(
                "SER-1",
                "Model X",
                true,
                BigDecimal.valueOf(45.0),
                BigDecimal.valueOf(-93.0)
        );
        sensor.onCreate();
        return sensor;
    }

    @Test
    @DisplayName("fromEntity returns null for null input")
    void fromEntityNullSafe() {
        assertNull(SensorDTO.fromEntity(null));
    }

    @Test
    @DisplayName("fromEntity copies all exposed fields")
    void fromEntityCopiesFields() {
        Sensor sensor = sensorEntity();

        SensorDTO dto = SensorDTO.fromEntity(sensor);

        assertNotNull(dto);
        assertEquals(sensor.getSensorUuid(), dto.sensorUuid());
        assertEquals(sensor.getSerialNumber(), dto.serialNumber());
        assertEquals(sensor.getModel(), dto.model());
        assertEquals(sensor.isActive(), dto.active());
        assertEquals(sensor.getLatitude(), dto.latitude());
        assertEquals(sensor.getLongitude(), dto.longitude());
        assertEquals(sensor.getCreatedAt(), dto.createdAt());
    }

    @Test
    @DisplayName("toNewEntity maps mutable fields and leaves lifecycle values null")
    void toNewEntityCopiesMutableFields() {
        SensorDTO dto = new SensorDTO(
                null,
                "SER-2",
                "Model Y",
                false,
                BigDecimal.valueOf(1.23),
                BigDecimal.valueOf(4.56),
                null
        );

        Sensor entity = SensorDTO.toNewEntity(dto);

        assertNotNull(entity);
        assertEquals("SER-2", entity.getSerialNumber());
        assertEquals("Model Y", entity.getModel());
        assertFalse(entity.isActive());
        assertEquals(BigDecimal.valueOf(1.23), entity.getLatitude());
        assertEquals(BigDecimal.valueOf(4.56), entity.getLongitude());
        assertNull(entity.getSensorUuid(), "Lifecycle field should remain unset");
        assertNull(entity.getCreatedAt(), "Lifecycle field should remain unset");
    }

    @Test
    @DisplayName("applyToEntity updates mutable fields while keeping identifiers")
    void applyToEntityUpdatesMutableFields() {
        Sensor entity = sensorEntity();
        UUID originalUuid = entity.getSensorUuid();
        String originalSerial = entity.getSerialNumber();
        LocalDateTime originalCreated = entity.getCreatedAt();

        SensorDTO updates = new SensorDTO(
                UUID.randomUUID(),
                "IGNORED-SERIAL",
                "Model Z",
                false,
                BigDecimal.valueOf(9.99),
                BigDecimal.valueOf(-1.11),
                LocalDateTime.now().plusDays(1)
        );

        SensorDTO.applyToEntity(entity, updates);

        assertEquals("Model Z", entity.getModel());
        assertFalse(entity.isActive());
        assertEquals(BigDecimal.valueOf(9.99), entity.getLatitude());
        assertEquals(BigDecimal.valueOf(-1.11), entity.getLongitude());
        assertEquals(originalSerial, entity.getSerialNumber(), "Serial number should remain unchanged");
        assertEquals(originalUuid, entity.getSensorUuid(), "UUID should remain unchanged");
        assertEquals(originalCreated, entity.getCreatedAt(), "Creation timestamp should remain unchanged");
    }

    @Test
    @DisplayName("applyToEntity tolerates null arguments")
    void applyToEntityNullSafe() {
        SensorDTO.applyToEntity(null, new SensorDTO(null, null, null, false, null, null, null));
        SensorDTO.applyToEntity(sensorEntity(), null);
    }
}