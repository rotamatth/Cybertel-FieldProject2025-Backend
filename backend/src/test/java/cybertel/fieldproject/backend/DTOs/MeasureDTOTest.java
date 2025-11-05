package cybertel.fieldproject.backend.DTOs;

import cybertel.fieldproject.backend.entities.Measure;
import cybertel.fieldproject.backend.entities.MeasurementType;
import cybertel.fieldproject.backend.entities.Sensor;
import cybertel.fieldproject.backend.entities.SoilSensorType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("MeasureDTO conversions")
class MeasureDTOTest {

    private static Sensor sensor(String serial) {
        Sensor sensor = new Sensor(serial, "Model-X", true, null, null);
        sensor.onCreate();
        return sensor;
    }

    /**
     * Helper to create a MeasurementType via setters (since constructor was removed).
     */
    private static MeasurementType type(String name, String unit) {
        MeasurementType type = new MeasurementType();
        type.setName(name);
        type.setUnit(unit);
        type.setSensorType(SoilSensorType.TEMP);
        return type;
    }

    @Test
    @DisplayName("toMeasureDTO extracts nested sensor/type data")
    void toDtoExtractsAllFields() {
        String serial = UUID.randomUUID().toString();
        Sensor sensor = sensor(serial);
        MeasurementType type = type("temperature", "°C");
        LocalDateTime recordedAt = LocalDateTime.of(2024, 3, 1, 12, 0);
        Measure measure = new Measure(sensor, type, BigDecimal.valueOf(21.5), recordedAt);

        MeasureDTO dto = Measure.toMeasureDTO(measure);

        assertEquals(serial, dto.serialNumber());
        assertEquals("temperature", dto.measurementType());
        assertEquals(BigDecimal.valueOf(21.5), dto.value());
        assertEquals("°C", dto.unit());
        assertEquals(recordedAt, dto.recordedAt());
    }

    @Test
    @DisplayName("DTO round-trip through Measure preserves data")
    void roundTrip() {
        String serial = UUID.randomUUID().toString();
        LocalDateTime recordedAt = LocalDateTime.of(2024, 5, 10, 18, 45);
        MeasureDTO original = new MeasureDTO(serial, "humidity", BigDecimal.valueOf(55.3), "%", recordedAt);

        Sensor sensor = sensor(serial);
        MeasurementType type = type(original.measurementType(), original.unit());
        Measure measure = new Measure(sensor, type, original.value(), original.recordedAt());

        MeasureDTO roundTrip = Measure.toMeasureDTO(measure);

        assertEquals(original, roundTrip);
    }

    @Test
    @DisplayName("toMeasureDTO tolerates null unit/timestamps")
    void toDtoNullSafe() {
        String serial = UUID.randomUUID().toString();
        Sensor sensor = sensor(serial);
        MeasurementType type = type("ph", null);
        Measure measure = new Measure();
        measure.setSensor(sensor);
        measure.setMeasurementType(type);
        measure.setValue(BigDecimal.valueOf(7.1));
        measure.setRecordedAt(null);

        MeasureDTO dto = Measure.toMeasureDTO(measure);

        assertEquals(serial, dto.serialNumber());
        assertEquals("ph", dto.measurementType());
        assertEquals(BigDecimal.valueOf(7.1), dto.value());
        assertNull(dto.unit());
        assertNull(dto.recordedAt());
    }
}