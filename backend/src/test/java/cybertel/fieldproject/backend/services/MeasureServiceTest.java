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
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests for MeasureService — verifies persistence logic and data transformations.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("MeasureService")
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
        Sensor sensor = new Sensor(serial, "Model-X", true, null, null);
        sensor.onCreate();
        return sensor;
    }

    /**
     * Helper for creating MeasurementType using setters
     * (since constructor was removed in MeasurementType).
     */
    private static MeasurementType type(String name, String unit) {
        MeasurementType type = new MeasurementType();
        type.setName(name);
        type.setUnit(unit);
        type.setSensorType(SoilSensorType.TEMP);
        return type;
    }

    // -------------------------------------------------------------------------
    // saveMeasurement
    // -------------------------------------------------------------------------
    @Nested
    @DisplayName("saveMeasurement")
    class SaveMeasurement {

        @Test
        @DisplayName("Persists measurement for known sensor/type and sets timestamp")
        void persistsMeasurement() {
            String serial = UUID.randomUUID().toString();
            Sensor sensor = sensor(serial);
            MeasurementType type = type("temperature", "°C");

            when(sensorRepository.findBySerialNumber(serial)).thenReturn(Optional.of(sensor));
            when(measurementTypeRepository.findByNameIgnoreCase("temperature")).thenReturn(Optional.of(type));
            when(measureRepository.save(any(Measure.class))).thenAnswer(inv -> inv.getArgument(0));

            Measure saved = service.saveMeasurement(serial, "temperature", BigDecimal.valueOf(21.5));

            assertSame(sensor, saved.getSensor());
            assertSame(type, saved.getMeasurementType());
            assertEquals(BigDecimal.valueOf(21.5), saved.getValue());
            assertNotNull(saved.getRecordedAt());

            verify(sensorRepository).findBySerialNumber(serial);
            verify(measurementTypeRepository).findByNameIgnoreCase("temperature");
            verify(measureRepository).save(saved);
        }

        @Test
        @DisplayName("Throws when sensor is missing")
        void sensorMissing() {
            when(sensorRepository.findBySerialNumber("missing")).thenReturn(Optional.empty());

            assertThrows(IllegalArgumentException.class,
                    () -> service.saveMeasurement("missing", "temperature", BigDecimal.ONE));

            verify(sensorRepository).findBySerialNumber("missing");
            verifyNoInteractions(measurementTypeRepository);
            verifyNoInteractions(measureRepository);
        }

        @Test
        @DisplayName("Throws when measurement type is missing")
        void measurementTypeMissing() {
            String serial = UUID.randomUUID().toString();
            Sensor sensor = sensor(serial);
            when(sensorRepository.findBySerialNumber(serial)).thenReturn(Optional.of(sensor));
            when(measurementTypeRepository.findByNameIgnoreCase("temperature")).thenReturn(Optional.empty());

            assertThrows(IllegalArgumentException.class,
                    () -> service.saveMeasurement(serial, "temperature", BigDecimal.TEN));

            verify(sensorRepository).findBySerialNumber(serial);
            verify(measurementTypeRepository).findByNameIgnoreCase("temperature");
            verifyNoInteractions(measureRepository);
        }
    }

    // -------------------------------------------------------------------------
    // getLatestMeasurements
    // -------------------------------------------------------------------------
    @Nested
    @DisplayName("getLatestMeasurements")
    class GetLatestMeasurements {

        @Test
        @DisplayName("Returns DTOs when sensor belongs to user")
        void returnsDTOs() {
            String serialUuid = UUID.randomUUID().toString();
            String userId = "kc-1";
            Sensor sensor = sensor(serialUuid);
            MeasurementType type = type("temperature", "°C");
            Measure measure = new Measure(sensor, type, BigDecimal.ONE, LocalDateTime.of(2024, 1, 1, 0, 0));

            when(sensorRepository.findBySensorUuidAndUserId(UUID.fromString(serialUuid), userId))
                    .thenReturn(Optional.of(sensor));
            when(measureRepository.findTop10BySensor_SerialNumberOrderByRecordedAtDesc(serialUuid))
                    .thenReturn(List.of(measure));

            List<MeasureDTO> DTOs = service.getLatestMeasurements(serialUuid, userId);

            assertEquals(1, DTOs.size());
            MeasureDTO dto = DTOs.getFirst();
            assertEquals(serialUuid, dto.serialNumber());
            assertEquals("temperature", dto.measurementType());
            assertEquals(BigDecimal.ONE, dto.value());

            verify(sensorRepository).findBySensorUuidAndUserId(UUID.fromString(serialUuid), userId);
            verify(measureRepository).findTop10BySensor_SerialNumberOrderByRecordedAtDesc(serialUuid);
        }

        @Test
        @DisplayName("Throws when sensor does not belong to user")
        void throwsWhenSensorMissing() {
            String serialUuid = UUID.randomUUID().toString();
            String userId = "kc-2";
            when(sensorRepository.findBySensorUuidAndUserId(UUID.fromString(serialUuid), userId))
                    .thenReturn(Optional.empty());

            assertThrows(IllegalArgumentException.class,
                    () -> service.getLatestMeasurements(serialUuid, userId));

            verify(sensorRepository).findBySensorUuidAndUserId(UUID.fromString(serialUuid), userId);
            verifyNoInteractions(measureRepository);
        }
    }

    // -------------------------------------------------------------------------
    // getAllMeasurements
    // -------------------------------------------------------------------------
    @Nested
    @DisplayName("getAllMeasurements")
    class GetAllMeasurements {

        @Test
        @DisplayName("Returns full history for owned sensor")
        void returnsAll() {
            String serialUuid = UUID.randomUUID().toString();
            String userId = "kc-3";
            Sensor sensor = sensor(serialUuid);
            MeasurementType type = type("humidity", "%");
            Measure measure = new Measure(sensor, type, BigDecimal.TEN, LocalDateTime.of(2024, 2, 2, 2, 2));

            when(sensorRepository.findBySensorUuidAndUserId(UUID.fromString(serialUuid), userId))
                    .thenReturn(Optional.of(sensor));
            when(measureRepository.findAllBySensor_SerialNumberOrderByRecordedAtDesc(serialUuid))
                    .thenReturn(List.of(measure));

            List<MeasureDTO> DTOs = service.getAllMeasurements(serialUuid, userId);

            assertEquals(1, DTOs.size());
            MeasureDTO dto = DTOs.getFirst();
            assertEquals("humidity", dto.measurementType());
            assertEquals(BigDecimal.TEN, dto.value());
            assertEquals("%", dto.unit());

            verify(sensorRepository).findBySensorUuidAndUserId(UUID.fromString(serialUuid), userId);
            verify(measureRepository).findAllBySensor_SerialNumberOrderByRecordedAtDesc(serialUuid);
        }

        @Test
        @DisplayName("Throws when sensor lookup fails")
        void throwsWhenSensorMissing() {
            String serialUuid = UUID.randomUUID().toString();
            String userId = "kc-4";
            when(sensorRepository.findBySensorUuidAndUserId(UUID.fromString(serialUuid), userId))
                    .thenReturn(Optional.empty());

            assertThrows(IllegalArgumentException.class,
                    () -> service.getAllMeasurements(serialUuid, userId));

            verify(sensorRepository).findBySensorUuidAndUserId(UUID.fromString(serialUuid), userId);
            verifyNoInteractions(measureRepository);
        }
    }
}