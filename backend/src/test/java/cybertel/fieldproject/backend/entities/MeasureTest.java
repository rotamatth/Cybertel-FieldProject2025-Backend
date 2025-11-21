package cybertel.fieldproject.backend.entities;

import cybertel.fieldproject.backend.TestFixtures;
import cybertel.fieldproject.backend.DTOs.MeasureDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Measure & MeasurementType entities")
class MeasureTest {

    private Sensor sensor() {
        Sensor s = TestFixtures.sampleSensor("sensor-123");
        s.onCreate();
        return s;
    }

    private MeasurementType type() {
        return TestFixtures.sampleMeasurementType();
    }

    // -------------------------------------------------------------------------
    // Constructors - Happy paths
    // -------------------------------------------------------------------------
    @Nested
    class ConstructorHappyPaths {

        @Test
        @DisplayName("Full constructor assigns all fields correctly")
        void fullConstructor() {
            Sensor s = sensor();
            MeasurementType t = type();
            BigDecimal v = new BigDecimal("21.500");
            LocalDateTime ts = LocalDateTime.of(2024, 1, 10, 12, 0);

            Measure m = new Measure(s, t, v, ts);

            assertThat(m.getSensor()).isSameAs(s);
            assertThat(m.getMeasurementType()).isSameAs(t);
            assertThat(m.getValue()).isEqualTo(v);
            assertThat(m.getRecordedAt()).isEqualTo(ts);
        }

        @Test
        @DisplayName("Constructor without timestamp sets recordedAt to now")
        void constructorAssignsNow() {
            Sensor s = sensor();
            MeasurementType t = type();
            BigDecimal v = new BigDecimal("60");

            LocalDateTime before = LocalDateTime.now();
            Measure m = new Measure(s, t, v);
            LocalDateTime after = LocalDateTime.now();

            assertThat(m.getRecordedAt()).isBetween(before.minusSeconds(1), after.plusSeconds(1));
        }
    }

    // -------------------------------------------------------------------------
    // Constructors - Assertion failure branches
    // -------------------------------------------------------------------------
    @Nested
    class ConstructorFailureBranches {

        @Test void fullConstructorFailsWhenSensorNull() {
            assertThatThrownBy(() ->
                    new Measure(null, type(), BigDecimal.ONE, LocalDateTime.now())
            ).isInstanceOf(AssertionError.class);
        }

        @Test void fullConstructorFailsWhenTypeNull() {
            assertThatThrownBy(() ->
                    new Measure(sensor(), null, BigDecimal.ONE, LocalDateTime.now())
            ).isInstanceOf(AssertionError.class);
        }

        @Test void fullConstructorFailsWhenValueNull() {
            assertThatThrownBy(() ->
                    new Measure(sensor(), type(), null, LocalDateTime.now())
            ).isInstanceOf(AssertionError.class);
        }

        @Test void fullConstructorFailsWhenTimestampNull() {
            assertThatThrownBy(() ->
                    new Measure(sensor(), type(), BigDecimal.ONE, null)
            ).isInstanceOf(AssertionError.class);
        }

        // Second constructor branches
        @Test void noTsConstructorFailsWhenSensorNull() {
            assertThatThrownBy(() ->
                    new Measure(null, type(), BigDecimal.ONE)
            ).isInstanceOf(AssertionError.class);
        }

        @Test void noTsConstructorFailsWhenTypeNull() {
            assertThatThrownBy(() ->
                    new Measure(sensor(), null, BigDecimal.ONE)
            ).isInstanceOf(AssertionError.class);
        }

        @Test void noTsConstructorFailsWhenValueNull() {
            assertThatThrownBy(() ->
                    new Measure(sensor(), type(), null)
            ).isInstanceOf(AssertionError.class);
        }
    }

    // -------------------------------------------------------------------------
    // readMeasureMessage
    // -------------------------------------------------------------------------
    @Test
    @DisplayName("readMeasureMessage returns payload as text")
    void readMeasureMessage() {
        Measure m = new Measure();
        String payload = "abc123";

        assertThat(m.readMeasureMessage(payload.getBytes(StandardCharsets.UTF_8)))
                .isEqualTo(payload);
    }

    // -------------------------------------------------------------------------
    // toMeasureDTO
    // -------------------------------------------------------------------------
    @Test
    @DisplayName("toMeasureDTO maps entity to DTO correctly")
    void toMeasureDTO() {
        Sensor s = sensor();
        MeasurementType t = type();
        BigDecimal v = new BigDecimal("33.1");
        LocalDateTime ts = LocalDateTime.of(2024, 5, 20, 10, 0);

        Measure m = new Measure(s, t, v, ts);

        MeasureDTO dto = Measure.toMeasureDTO(m);

        assertThat(dto.serialNumber()).isEqualTo(s.getSerialNumber());
        assertThat(dto.measurementType()).isEqualTo(t.getName());
        assertThat(dto.unit()).isEqualTo(t.getUnit());
        assertThat(dto.value()).isEqualTo(v);
        assertThat(dto.recordedAt()).isEqualTo(ts);
    }

    // -------------------------------------------------------------------------
    // MeasurementType
    // -------------------------------------------------------------------------
    @Nested
    class MeasurementTypeSemantics {

        @Test
        @DisplayName("Getters and setters work")
        void gettersSetters() {
            MeasurementType t = new MeasurementType();

            t.setId(42L);
            t.setName("A");
            t.setUnit("U");
            t.setSensorType(SoilSensorType.TEMP);

            assertThat(t.getId()).isEqualTo(42L);
            assertThat(t.getName()).isEqualTo("A");
            assertThat(t.getUnit()).isEqualTo("U");
            assertThat(t.getSensorType()).isEqualTo(SoilSensorType.TEMP);
        }
    }
}