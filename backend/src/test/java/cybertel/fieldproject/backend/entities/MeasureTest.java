package cybertel.fieldproject.backend.entities;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for Measure and MeasurementType entities.
 */
@DisplayName("Measure & MeasurementType entities")
class MeasureTest {

    private static Sensor sensor(String serial) {
        Sensor sensor = new Sensor(serial, "Model-X", true, null, null);
        sensor.onCreate(); // simulate JPA lifecycle to populate UUID/timestamp
        return sensor;
    }

    /**
     * Helper for creating MeasurementType using setters
     * (since constructor was removed in the entity).
     */
    private static MeasurementType type(String name, String unit) {
        MeasurementType type = new MeasurementType();
        type.setName(name);
        type.setUnit(unit);
        type.setSensorType(SoilSensorType.TEMP);
        return type;
    }

    // -------------------------------------------------------------------------
    // Nested: Constructors
    // -------------------------------------------------------------------------
    @Nested
    @DisplayName("Measure constructors")
    class Constructors {

        @Test
        @DisplayName("Full constructor stores every field")
        void fullConstructor() {
            Sensor sensor = sensor(UUID.randomUUID().toString());
            MeasurementType type = type("temperature", "°C");
            LocalDateTime timestamp = LocalDateTime.of(2024, 1, 15, 10, 30);

            Measure measure = new Measure(sensor, type, BigDecimal.valueOf(21.5), timestamp);

            assertSame(sensor, measure.getSensor());
            assertSame(type, measure.getMeasurementType());
            assertEquals(BigDecimal.valueOf(21.5), measure.getValue());
            assertEquals(timestamp, measure.getRecordedAt());
        }

        @Test
        @DisplayName("Constructor without timestamp populates recordedAt now")
        void constructorAssignsTimestamp() {
            Sensor sensor = sensor(UUID.randomUUID().toString());
            MeasurementType type = type("humidity", "%");

            LocalDateTime before = LocalDateTime.now();
            Measure measure = new Measure(sensor, type, BigDecimal.valueOf(60));
            LocalDateTime after = LocalDateTime.now();

            assertNotNull(measure.getRecordedAt(), "recordedAt should be initialised");
            assertFalse(measure.getRecordedAt().isBefore(before.minusSeconds(1)));
            assertFalse(measure.getRecordedAt().isAfter(after.plusSeconds(1)));
        }
    }

    // -------------------------------------------------------------------------
    // readMeasureMessage
    // -------------------------------------------------------------------------
    @Test
    @DisplayName("readMeasureMessage converts payload bytes into text")
    void readMeasureMessage() {
        Measure measure = new Measure();
        String payload = "payload-data";

        String result = measure.readMeasureMessage(payload.getBytes(StandardCharsets.UTF_8));

        assertEquals(payload, result);
    }

    // -------------------------------------------------------------------------
    // Nested: MeasurementType
    // -------------------------------------------------------------------------
    @Nested
    @DisplayName("MeasurementType semantics")
    class MeasurementTypeSemantics {

        @Test
        @DisplayName("Holds and updates name, unit, and sensor type")
        void gettersSetters() {
            MeasurementType type = new MeasurementType();
            type.setId(42L);
            type.setName("Soil Temp");
            type.setUnit("°C");
            type.setSensorType(SoilSensorType.TEMP);

            assertEquals(42L, type.getId());
            assertEquals("Soil Temp", type.getName());
            assertEquals("°C", type.getUnit());
            assertEquals(SoilSensorType.TEMP, type.getSensorType());

            type.setName("Humidity");
            type.setUnit("%");
            type.setSensorType(SoilSensorType.HUM);

            assertEquals("Humidity", type.getName());
            assertEquals("%", type.getUnit());
            assertEquals(SoilSensorType.HUM, type.getSensorType());
        }
    }
}