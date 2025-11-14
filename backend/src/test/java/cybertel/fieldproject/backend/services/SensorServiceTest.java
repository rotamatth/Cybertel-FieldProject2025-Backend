package cybertel.fieldproject.backend.services;

import cybertel.fieldproject.backend.DTOs.SensorDTO;
import cybertel.fieldproject.backend.entities.NotificationSeverity;
import cybertel.fieldproject.backend.entities.Sensor;
import cybertel.fieldproject.backend.repositories.FarmSensorRepository;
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
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link SensorService}.
 * Validates CRUD logic, validation, and repository interaction.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SensorService – CRUD + validation")
class SensorServiceTest {

    @Mock
    private SensorRepository sensorRepository;

    @Mock
    private FarmSensorRepository farmSensorRepository;

    private SensorService sensorService;

    @BeforeEach
    void setup() {
        sensorService = new SensorService(sensorRepository, farmSensorRepository);
    }

    // ----------------------------------------------------------------------
    // Utility
    // ----------------------------------------------------------------------

    private static Sensor entity(String serial, UUID uuid) {
        Sensor sensor = new Sensor(
                serial,
                "Model-X",
                true,
                BigDecimal.TEN,
                BigDecimal.ONE
        );
        sensor.setCreatedAt(LocalDateTime.now());
        sensor.setSensorUuid(uuid);
        return sensor;
    }

    private static SensorDTO dto(String serial) {
        return new SensorDTO(
                null,
                serial,
                "Sensor Name",
                NotificationSeverity.SUCCESS,
                "Model-X",
                true,
                BigDecimal.valueOf(10.0),
                BigDecimal.valueOf(20.0),
                null
        );
    }

    @Nested
    @DisplayName("create()")
    class Create {

        /**
         * Ensures that create() refuses duplicate serial numbers.
         */
        @Test
        @DisplayName("Rejects duplicate serial numbers")
        void rejectsDuplicate() {
            when(sensorRepository.existsBySerialNumber("SER-1")).thenReturn(true);

            SensorDTO incoming = dto("SER-1");

            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> sensorService.create(incoming));

            assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
            verify(sensorRepository, never()).save(any());
        }

        /**
         * Ensures that create() persists a new sensor and returns the saved entity.
         */
        @Test
        @DisplayName("Persists new sensor and returns entity")
        void persistsNewSensor() {
            SensorDTO incoming = dto("SER-2");

            UUID assignedUuid = UUID.fromString("5f1d2c74-8b32-4aa1-9c1d-2b7f9e6e3f11");
            Sensor saved = entity("SER-2", assignedUuid);

            when(sensorRepository.existsBySerialNumber("SER-2")).thenReturn(false);
            when(sensorRepository.save(any(Sensor.class))).thenReturn(saved);

            Sensor result = sensorService.create(incoming);

            ArgumentCaptor<Sensor> captor = ArgumentCaptor.forClass(Sensor.class);
            verify(sensorRepository).save(captor.capture());
            Sensor persisted = captor.getValue();

            assertEquals("SER-2", persisted.getSerialNumber());
            assertEquals(assignedUuid, result.getSensorUuid());
        }
    }

    @Nested
    @DisplayName("update()")
    class Update {

        /**
         * Ensures update() modifies mutable fields and saves the updated entity.
         */
        @Test
        @DisplayName("Updates existing sensor")
        void updatesSensor() {

            UUID uuid = UUID.randomUUID();
            Sensor existing = entity("SER-3", uuid);

            when(sensorRepository.findBySensorUuid(uuid)).thenReturn(Optional.of(existing));
            when(sensorRepository.save(existing)).thenAnswer(inv -> inv.getArgument(0));

            SensorDTO updates = new SensorDTO(
                    uuid,
                    "SER-3",
                    "New Name",
                    NotificationSeverity.WARNING,
                    "NewModel",
                    false,
                    BigDecimal.ONE,
                    BigDecimal.TEN,
                    existing.getCreatedAt()
            );

            Sensor updated = sensorService.update(uuid, updates);

            assertEquals("NewModel", existing.getModel());
            assertFalse(existing.isActive());
            assertEquals(BigDecimal.ONE, existing.getLatitude());
            assertEquals(BigDecimal.TEN, existing.getLongitude());
            assertEquals(uuid, updated.getSensorUuid());

            verify(sensorRepository).save(existing);
        }

        /**
         * Ensures update() throws 404 if the sensor does not exist.
         */
        @Test
        @DisplayName("Throws 404 if sensor missing")
        void updateMissing() {
            UUID uuid = UUID.randomUUID();
            when(sensorRepository.findBySensorUuid(uuid)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> sensorService.update(uuid, dto("SER-X")));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        }
    }


    @Nested
    @DisplayName("delete()")
    class Delete {

        /**
         * Ensures delete() removes the sensor when found.
         */
        @Test
        @DisplayName("Deletes sensor when exists")
        void deletes() {
            UUID uuid = UUID.randomUUID();
            Sensor existing = entity("SER-4", uuid);

            when(sensorRepository.findBySensorUuid(uuid)).thenReturn(Optional.of(existing));

            String msg = sensorService.delete(uuid);

            verify(sensorRepository).delete(existing);
            assertEquals("Sensor " + uuid + " deleted successfully", msg);
        }

        /**
         * Ensures delete() throws 404 if the sensor does not exist.
         */
        @Test
        @DisplayName("Throws 404 if deleting missing sensor")
        void deleteMissing() {
            UUID uuid = UUID.randomUUID();
            when(sensorRepository.findBySensorUuid(uuid)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> sensorService.delete(uuid));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        }
    }
}