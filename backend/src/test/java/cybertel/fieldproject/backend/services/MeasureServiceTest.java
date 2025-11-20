package cybertel.fieldproject.backend.services;

import cybertel.fieldproject.backend.DTOs.MeasureDTO;
import cybertel.fieldproject.backend.entities.Measure;
import cybertel.fieldproject.backend.entities.MeasurementType;
import cybertel.fieldproject.backend.entities.Sensor;
import cybertel.fieldproject.backend.entities.SoilSensorType;
import cybertel.fieldproject.backend.repositories.MeasureRepository;
import cybertel.fieldproject.backend.repositories.MeasurementTypeRepository;
import cybertel.fieldproject.backend.repositories.SensorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link MeasureService} verifying correctness of measurement persistence
 * and retrieval logic, including ownership validation.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("MeasureService – Measurement persistence & retrieval")
class MeasureServiceTest {

    @Mock
    private MeasureRepository measureRepository;

    @Mock
    private SensorRepository sensorRepository;

    @Mock
    private MeasurementTypeRepository measurementTypeRepository;

    private MeasureService service;

    @BeforeEach
    void setUp() {
        service = new MeasureService(measureRepository, sensorRepository, measurementTypeRepository);
    }

    private static Sensor sensor(String serial) {
        Sensor s = new Sensor(serial, "Model-X", true, BigDecimal.TEN, BigDecimal.ONE);
        s.onCreate();
        return s;
    }

    private static MeasurementType type(String name, String unit) {
        MeasurementType t = new MeasurementType();
        t.setName(name);
        t.setUnit(unit);
        t.setSensorType(SoilSensorType.TEMP);
        return t;
    }

    // -------------------------------------------------------------------------
    // saveMeasurement
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("saveMeasurement()")
    class SaveMeasurement {

        /**
         * Ensures a new measurement is persisted when both sensor and type exist.
         */
        @Test
        @DisplayName("Persists measurement for existing sensor & type")
        void persistsMeasurement() {
            String serial = "SER-123";
            Sensor sensor = sensor(serial);
            MeasurementType type = type("temperature", "°C");

            when(sensorRepository.findBySerialNumber(serial)).thenReturn(Optional.of(sensor));
            when(measurementTypeRepository.findByNameIgnoreCase("temperature")).thenReturn(Optional.of(type));
            when(measureRepository.save(any(Measure.class))).thenAnswer(inv -> inv.getArgument(0));

            Measure saved = service.saveMeasurement(serial, "temperature", BigDecimal.valueOf(21.5));

            assertEquals(sensor, saved.getSensor());
            assertEquals(type, saved.getMeasurementType());
            assertEquals(BigDecimal.valueOf(21.5), saved.getValue());
            assertNotNull(saved.getRecordedAt());

            verify(sensorRepository).findBySerialNumber(serial);
            verify(measurementTypeRepository).findByNameIgnoreCase("temperature");
            verify(measureRepository).save(saved);
        }

        /**
         * Ensures an exception is thrown when the sensor does not exist.
         */
        @Test
        @DisplayName("Throws when sensor is missing")
        void sensorMissing() {
            when(sensorRepository.findBySerialNumber("missing")).thenReturn(Optional.empty());

            assertThrows(IllegalArgumentException.class,
                    () -> service.saveMeasurement("missing", "temperature", BigDecimal.ONE));

            verify(sensorRepository).findBySerialNumber("missing");
            verifyNoInteractions(measurementTypeRepository, measureRepository);
        }

        /**
         * Ensures an exception is thrown when the measurement type does not exist.
         */
        @Test
        @DisplayName("Throws when measurement type is missing")
        void measurementTypeMissing() {
            Sensor sensor = sensor("SER-A");
            when(sensorRepository.findBySerialNumber("SER-A")).thenReturn(Optional.of(sensor));
            when(measurementTypeRepository.findByNameIgnoreCase("temperature"))
                    .thenReturn(Optional.empty());

            assertThrows(IllegalArgumentException.class,
                    () -> service.saveMeasurement("SER-A", "temperature", BigDecimal.TEN));

            verify(sensorRepository).findBySerialNumber("SER-A");
            verify(measurementTypeRepository).findByNameIgnoreCase("temperature");
            verifyNoInteractions(measureRepository);
        }
    }

    // -------------------------------------------------------------------------
    // getLatestMeasurements
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("getLatestMeasurements()")
    class GetLatestMeasurements {

        /**
         * Ensures DTOs are returned when the sensor belongs to the authenticated user.
         */
        @Test
        @DisplayName("Returns DTOs for owned sensor")
        void returnsDTOs() {
            String serial = "SER-XYZ";
            String user = "kc-1";
            Sensor sensor = sensor(serial);
            MeasurementType type = type("temperature", "°C");

            Measure measure = new Measure(sensor, type, BigDecimal.ONE,
                    LocalDateTime.of(2024, 1, 1, 0, 0));

            when(sensorRepository.findBySensorSerialAndUserId(serial, user))
                    .thenReturn(Optional.of(sensor));
            when(measureRepository.findTop10BySensor_SerialNumberOrderByRecordedAtDesc(serial))
                    .thenReturn(List.of(measure));

            List<MeasureDTO> list = service.getLatestMeasurements(serial, user);

            assertEquals(1, list.size());
            MeasureDTO dto = list.getFirst();

            assertEquals(serial, dto.serialNumber());
            assertEquals("temperature", dto.measurementType());
            assertEquals(BigDecimal.ONE, dto.value());

            verify(sensorRepository).findBySensorSerialAndUserId(serial, user);
            verify(measureRepository).findTop10BySensor_SerialNumberOrderByRecordedAtDesc(serial);
        }

        /**
         * Ensures missing sensor (wrong ownership) throws an exception.
         */
        @Test
        @DisplayName("Throws when sensor not owned by user")
        void throwsWhenSensorMissing() {
            when(sensorRepository.findBySensorSerialAndUserId("SER-XYZ", "kc-1"))
                    .thenReturn(Optional.empty());

            assertThrows(IllegalArgumentException.class,
                    () -> service.getLatestMeasurements("SER-XYZ", "kc-1"));

            verify(sensorRepository).findBySensorSerialAndUserId("SER-XYZ", "kc-1");
            verifyNoInteractions(measureRepository);
        }
    }

    // -------------------------------------------------------------------------
    // getAllMeasurements
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("getAllMeasurements()")
    class GetAllMeasurements {

        /**
         * Ensures full historical measurements are returned for an owned sensor.
         */
        @Test
        @DisplayName("Returns complete history for owned sensor")
        void returnsAll() {
            String serial = "SER-555";
            String user = "kc-2";
            Sensor sensor = sensor(serial);
            MeasurementType type = type("humidity", "%");

            Measure measure =
                    new Measure(sensor, type, BigDecimal.TEN,
                            LocalDateTime.of(2024, 2, 2, 2, 2));

            when(sensorRepository.findBySensorSerialAndUserId(serial, user))
                    .thenReturn(Optional.of(sensor));
            when(measureRepository.findAllBySensor_SerialNumberOrderByRecordedAtDesc(serial))
                    .thenReturn(List.of(measure));

            List<MeasureDTO> list = service.getAllMeasurements(serial, user);

            assertEquals(1, list.size());
            MeasureDTO dto = list.getFirst();

            assertEquals("humidity", dto.measurementType());
            assertEquals(BigDecimal.TEN, dto.value());
            assertEquals("%", dto.unit());

            verify(sensorRepository).findBySensorSerialAndUserId(serial, user);
            verify(measureRepository).findAllBySensor_SerialNumberOrderByRecordedAtDesc(serial);
        }

        /**
         * Ensures missing sensor ownership triggers exception.
         */
        @Test
        @DisplayName("Throws when sensor not owned by user")
        void throwsWhenSensorMissing() {
            when(sensorRepository.findBySensorSerialAndUserId("SER-555", "kc-2"))
                    .thenReturn(Optional.empty());

            assertThrows(IllegalArgumentException.class,
                    () -> service.getAllMeasurements("SER-555", "kc-2"));

            verify(sensorRepository).findBySensorSerialAndUserId("SER-555", "kc-2");
            verifyNoInteractions(measureRepository);
        }
    }
}