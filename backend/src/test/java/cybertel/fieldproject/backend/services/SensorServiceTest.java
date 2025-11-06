package cybertel.fieldproject.backend.services;

import cybertel.fieldproject.backend.DTOs.SensorDTO;
import cybertel.fieldproject.backend.entities.Sensor;
import cybertel.fieldproject.backend.repositories.SensorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link SensorService}.
 * Ensures correct CRUD, validation, and mapping logic.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SensorService – CRUD and validation")
class SensorServiceTest {

    @Mock
    private SensorRepository sensorRepository;

    private SensorService sensorService;

    @BeforeEach
    void setup() {
        sensorService = new SensorService(sensorRepository);
    }

    private static Sensor sensorEntity(String serial, UUID uuid) {
        Sensor sensor = new Sensor(
                serial,
                "Model",
                true,
                BigDecimal.valueOf(10.1),
                BigDecimal.valueOf(11.2)
        );
        sensor.onCreate();
        if (uuid != null) {
            try {
                var field = Sensor.class.getDeclaredField("sensorUuid");
                field.setAccessible(true);
                field.set(sensor, uuid);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        }
        return sensor;
    }

    @Test
    @DisplayName("getAllSensors maps entities to DTOs")
    void getAllSensors() {
        Sensor first = sensorEntity("SER-1", UUID.randomUUID());
        Sensor second = sensorEntity("SER-2", UUID.randomUUID());

        when(sensorRepository.findAll()).thenReturn(List.of(first, second));

        List<SensorDTO> DTOs = sensorService.getAllSensors();

        assertEquals(2, DTOs.size());
        assertEquals(first.getSerialNumber(), DTOs.get(0).serialNumber());
        assertEquals(second.getSerialNumber(), DTOs.get(1).serialNumber());
    }

    // ----------------------------------------------------------------------
    @Nested
    @DisplayName("getByUuid")
    class GetByUuid {

        @Test
        @DisplayName("Returns DTO when sensor exists")
        void returnsDto() {
            UUID uuid = UUID.randomUUID();
            Sensor sensor = sensorEntity("SER-3", uuid);
            when(sensorRepository.findBySensorUuid(uuid)).thenReturn(Optional.of(sensor));

            SensorDTO dto = sensorService.getByUuid(uuid);

            assertEquals(uuid, dto.sensorUuid());
            verify(sensorRepository).findBySensorUuid(uuid);
        }

        @Test
        @DisplayName("Throws 404 when sensor not found")
        void throwsWhenMissing() {
            UUID uuid = UUID.randomUUID();
            when(sensorRepository.findBySensorUuid(uuid)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> sensorService.getByUuid(uuid));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        }
    }

    // ----------------------------------------------------------------------
    @Nested
    @DisplayName("create")
    class Create {

        @Test
        @DisplayName("Rejects duplicate serial numbers")
        void rejectsDuplicate() {
            SensorDTO incoming = new SensorDTO(null, "SER-4", "Model", true, null, null, null);
            when(sensorRepository.existsBySerialNumber("SER-4")).thenReturn(true);

            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> sensorService.create(incoming));

            assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
            verify(sensorRepository, never()).save(any());
        }

        @Test
        @DisplayName("Persists new sensor and returns DTO")
        void persistsNewSensor() {
            SensorDTO incoming = new SensorDTO(
                    null,
                    "SER-5",
                    "Model",
                    false,
                    BigDecimal.valueOf(1.0),
                    BigDecimal.valueOf(2.0),
                    null
            );
            Sensor saved = sensorEntity("SER-5", UUID.randomUUID());

            when(sensorRepository.existsBySerialNumber("SER-5")).thenReturn(false);
            when(sensorRepository.save(any(Sensor.class))).thenReturn(saved);

            SensorDTO result = sensorService.create(incoming);

            ArgumentCaptor<Sensor> captor = ArgumentCaptor.forClass(Sensor.class);
            verify(sensorRepository).save(captor.capture());
            Sensor toPersist = captor.getValue();

            assertEquals("SER-5", toPersist.getSerialNumber());
            assertEquals("Model", toPersist.getModel());
            assertFalse(toPersist.isActive());
            assertEquals(saved.getSensorUuid(), result.sensorUuid());
            assertEquals(saved.getCreatedAt(), result.createdAt());
        }
    }

    // ----------------------------------------------------------------------
    @Nested
    @DisplayName("update")
    class Update {

        @Test
        @DisplayName("Updates mutable fields on existing sensor")
        void updatesExisting() {
            UUID uuid = UUID.randomUUID();
            Sensor existing = sensorEntity("SER-6", uuid);
            when(sensorRepository.findBySensorUuid(uuid)).thenReturn(Optional.of(existing));
            when(sensorRepository.save(existing)).thenAnswer(inv -> inv.getArgument(0));

            SensorDTO updates = new SensorDTO(
                    uuid,
                    existing.getSerialNumber(),
                    "New Model",
                    false,
                    BigDecimal.ONE,
                    BigDecimal.TEN,
                    existing.getCreatedAt()
            );

            SensorDTO result = sensorService.update(uuid, updates);

            assertEquals("New Model", existing.getModel());
            assertFalse(existing.isActive());
            assertEquals(BigDecimal.ONE, existing.getLatitude());
            assertEquals(BigDecimal.TEN, existing.getLongitude());
            assertEquals(uuid, result.sensorUuid());
            verify(sensorRepository).save(existing);
        }

        @Test
        @DisplayName("Throws 404 when updating missing sensor")
        void updateMissing() {
            UUID uuid = UUID.randomUUID();
            when(sensorRepository.findBySensorUuid(uuid)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> sensorService.update(uuid, new SensorDTO(null, null, null, true, null, null, null)));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        }
    }

    // ----------------------------------------------------------------------
    @Nested
    @DisplayName("delete")
    class Delete {

        @Test
        @DisplayName("Deletes sensor when found")
        void deletes() {
            UUID uuid = UUID.randomUUID();
            Sensor existing = sensorEntity("SER-7", uuid);
            when(sensorRepository.findBySensorUuid(uuid)).thenReturn(Optional.of(existing));

            String message = sensorService.delete(uuid);

            verify(sensorRepository).delete(existing);
            assertEquals("Sensor " + uuid + " deleted successfully", message);
        }

        @Test
        @DisplayName("Throws 404 when deleting missing sensor")
        void deleteMissing() {
            UUID uuid = UUID.randomUUID();
            when(sensorRepository.findBySensorUuid(uuid)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> sensorService.delete(uuid));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        }
    }
}