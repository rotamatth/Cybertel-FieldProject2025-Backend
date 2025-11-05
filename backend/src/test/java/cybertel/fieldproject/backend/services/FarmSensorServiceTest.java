package cybertel.fieldproject.backend.services;

import cybertel.fieldproject.backend.DTOs.FarmSensorDTO;
import cybertel.fieldproject.backend.entities.Farm;
import cybertel.fieldproject.backend.entities.FarmSensor;
import cybertel.fieldproject.backend.entities.Sensor;
import cybertel.fieldproject.backend.entities.User;
import cybertel.fieldproject.backend.repositories.FarmRepository;
import cybertel.fieldproject.backend.repositories.FarmSensorRepository;
import cybertel.fieldproject.backend.repositories.SensorRepository;
import org.junit.jupiter.api.BeforeEach;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FarmSensorServiceTest {

    @Mock
    private FarmRepository farmRepository;

    @Mock
    private SensorRepository sensorRepository;

    @Mock
    private FarmSensorRepository farmSensorRepository;

    private FarmSensorService farmSensorService;

    @BeforeEach
    void setUp() {
        farmSensorService = new FarmSensorService(farmRepository, sensorRepository, farmSensorRepository);
    }

    @Test
    void assignSensorToFarmSavesAssignmentWhenChecksPass() {
        UUID farmUuid = UUID.randomUUID();
        String userId = "kc-user";
        Farm farm = createFarm(userId);
        farm.setFarmUuid(farmUuid);
        Sensor sensor = createSensor();

        when(farmRepository.findByFarmUuidAndUser_KeycloakId(farmUuid, userId)).thenReturn(Optional.of(farm));
        when(sensorRepository.findBySerialNumber("SN-001")).thenReturn(Optional.of(sensor));
        when(farmSensorRepository.existsBySensor(sensor)).thenReturn(false);

        FarmSensorDTO dto = new FarmSensorDTO("SN-001", "Probe", null);

        String response = farmSensorService.assignSensorToFarm(userId, farmUuid, dto);

        assertTrue(response.contains("Sensor 'SN-001' assigned successfully"));
        ArgumentCaptor<FarmSensor> captor = ArgumentCaptor.forClass(FarmSensor.class);
        verify(farmSensorRepository).save(captor.capture());
        FarmSensor saved = captor.getValue();
        assertSame(farm, saved.getFarm());
        assertSame(sensor, saved.getSensor());
        assertEquals("Probe", saved.getSensorName());
    }

    @Test
    void assignSensorToFarmValidatesOwnership() {
        UUID farmUuid = UUID.randomUUID();
        when(farmRepository.findByFarmUuidAndUser_KeycloakId(farmUuid, "kc-user")).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> farmSensorService.assignSensorToFarm("kc-user", farmUuid, new FarmSensorDTO("SN", "Name", null)));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verifyNoInteractions(sensorRepository, farmSensorRepository);
    }

    @Test
    void assignSensorToFarmRequiresExistingSensor() {
        UUID farmUuid = UUID.randomUUID();
        String userId = "kc-user";
        Farm farm = createFarm(userId);
        farm.setFarmUuid(farmUuid);

        when(farmRepository.findByFarmUuidAndUser_KeycloakId(farmUuid, userId)).thenReturn(Optional.of(farm));
        when(sensorRepository.findBySerialNumber("SN-404")).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> farmSensorService.assignSensorToFarm(userId, farmUuid, new FarmSensorDTO("SN-404", "Name", null)));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(farmSensorRepository, never()).save(any());
    }

    @Test
    void assignSensorToFarmDetectsExistingAssignment() {
        UUID farmUuid = UUID.randomUUID();
        String userId = "kc-user";
        Farm farm = createFarm(userId);
        farm.setFarmUuid(farmUuid);
        Sensor sensor = createSensor();

        when(farmRepository.findByFarmUuidAndUser_KeycloakId(farmUuid, userId)).thenReturn(Optional.of(farm));
        when(sensorRepository.findBySerialNumber(sensor.getSerialNumber())).thenReturn(Optional.of(sensor));
        when(farmSensorRepository.existsBySensor(sensor)).thenReturn(true);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> farmSensorService.assignSensorToFarm(userId, farmUuid,
                        new FarmSensorDTO(sensor.getSerialNumber(), "Name", null)));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(farmSensorRepository, never()).save(any());
    }

    @Test
    void getSensorsByFarmRequiresOwnership() {
        UUID farmUuid = UUID.randomUUID();
        when(farmRepository.findByFarmUuidAndUser_KeycloakId(farmUuid, "kc-user")).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> farmSensorService.getSensorsByFarm("kc-user", farmUuid));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void getSensorsByFarmReturnsMappedDTOs() {
        UUID farmUuid = UUID.randomUUID();
        String userId = "kc-user";
        Farm farm = createFarm(userId);
        farm.setFarmUuid(farmUuid);
        Sensor sensor = createSensor();
        FarmSensor farmSensor = new FarmSensor(farm, sensor, "Probe");
        farmSensor.onCreate();

        when(farmRepository.findByFarmUuidAndUser_KeycloakId(farmUuid, userId)).thenReturn(Optional.of(farm));
        when(farmSensorRepository.findByFarm(farm)).thenReturn(List.of(farmSensor));

        List<FarmSensorDTO> DTOs = farmSensorService.getSensorsByFarm(userId, farmUuid);

        assertEquals(1, DTOs.size());
        FarmSensorDTO dto = DTOs.getFirst();
        assertEquals(sensor.getSerialNumber(), dto.serialNumber());
        assertEquals("Probe", dto.sensorName());
        assertEquals(farmSensor.getFarmSensorUuid(), dto.farmSensorUuid());
    }

    @Test
    void unassignSensorRequiresExistingAssignment() {
        UUID assignmentUuid = UUID.randomUUID();
        when(farmSensorRepository.findByFarmSensorUuid(assignmentUuid)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> farmSensorService.unassignSensor("kc-user", assignmentUuid));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void unassignSensorValidatesOwnership() {
        UUID assignmentUuid = UUID.randomUUID();
        Farm farm = createFarm("kc-user");
        UUID farmUuid = UUID.randomUUID();
        farm.setFarmUuid(farmUuid);
        Sensor sensor = createSensor();
        FarmSensor assignment = new FarmSensor(farm, sensor, "Probe");

        when(farmSensorRepository.findByFarmSensorUuid(assignmentUuid)).thenReturn(Optional.of(assignment));
        when(farmRepository.findByFarmUuidAndUser_KeycloakId(farmUuid, "kc-user")).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> farmSensorService.unassignSensor("kc-user", assignmentUuid));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        verify(farmSensorRepository, never()).delete(any());
    }

    @Test
    void unassignSensorRemovesAssignmentWhenAuthorized() {
        UUID assignmentUuid = UUID.randomUUID();
        String userId = "kc-user";
        Farm farm = createFarm(userId);
        UUID farmUuid = UUID.randomUUID();
        farm.setFarmUuid(farmUuid);
        Sensor sensor = createSensor();
        FarmSensor assignment = new FarmSensor(farm, sensor, "Probe");

        when(farmSensorRepository.findByFarmSensorUuid(assignmentUuid)).thenReturn(Optional.of(assignment));
        when(farmRepository.findByFarmUuidAndUser_KeycloakId(farmUuid, userId)).thenReturn(Optional.of(farm));

        String response = farmSensorService.unassignSensor(userId, assignmentUuid);

        assertTrue(response.contains("Sensor unassigned successfully"));
        verify(farmSensorRepository).delete(assignment);
    }

    private static Farm createFarm(String keycloakId) {
        User user = new User(keycloakId, "username", "user@example.com", "First", "Last");
        return new Farm(user, "Farm", BigDecimal.ZERO, BigDecimal.ZERO);
    }

    private static Sensor createSensor() {
        return new Sensor("SN-001", "Model", true, BigDecimal.ZERO, BigDecimal.ZERO);
    }
}