package cybertel.fieldproject.backend.controllers;

import cybertel.fieldproject.backend.DTOs.FarmSensorDTO;
import cybertel.fieldproject.backend.TestFixtures;
import cybertel.fieldproject.backend.services.FarmSensorService;
import cybertel.fieldproject.backend.support.JwtTestUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class FarmSensorControllerTest {

    private FarmSensorService farmSensorService;
    private FarmSensorController farmSensorController;

    @BeforeEach
    void setUp() {
        farmSensorService = mock(FarmSensorService.class);
        farmSensorController = new FarmSensorController(farmSensorService);
    }

    private Jwt jwtWithSub(String sub) {
        return JwtTestUtils.jwt(builder -> builder.claim("sub", sub));
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // keycloakId() BRANCH COVERAGE
    // ─────────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getFarmSensors() throws IllegalArgumentException when jwt is null")
    void getFarmSensorsThrowsWhenJwtIsNull() {
        UUID farmUuid = UUID.randomUUID();

        assertThatThrownBy(() -> farmSensorController.getFarmSensors(null, farmUuid))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Missing 'sub' claim");

        verifyNoInteractions(farmSensorService);
    }

    @Test
    @DisplayName("getFarmSensors() throws IllegalArgumentException when 'sub' claim is missing")
    void getFarmSensorsThrowsWhenSubMissing() {
        Jwt jwtWithoutSub = JwtTestUtils.jwt(builder -> {});
        UUID farmUuid = UUID.randomUUID();

        assertThatThrownBy(() -> farmSensorController.getFarmSensors(jwtWithoutSub, farmUuid))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Missing 'sub' claim");

        verifyNoInteractions(farmSensorService);
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // HAPPY PATH TESTS
    // ─────────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getFarmSensors() returns list of sensors for given farm")
    void getFarmSensorsReturnsList() {
        String userId = TestFixtures.DEFAULT_KEYCLOAK_ID;
        Jwt jwt = jwtWithSub(userId);
        UUID farmUuid = UUID.randomUUID();

        FarmSensorDTO sensor1 = mock(FarmSensorDTO.class);
        FarmSensorDTO sensor2 = mock(FarmSensorDTO.class);
        List<FarmSensorDTO> sensors = List.of(sensor1, sensor2);

        when(farmSensorService.getSensorsByFarm(eq(userId), eq(farmUuid)))
                .thenReturn(sensors);

        ResponseEntity<List<FarmSensorDTO>> response =
                farmSensorController.getFarmSensors(jwt, farmUuid);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsExactlyElementsOf(sensors);
        verify(farmSensorService).getSensorsByFarm(eq(userId), eq(farmUuid));
    }

    @Test
    @DisplayName("assignSensor() returns 201 Created with success message")
    void assignSensorReturnsCreated() {
        String userId = TestFixtures.DEFAULT_KEYCLOAK_ID;
        Jwt jwt = jwtWithSub(userId);
        UUID farmUuid = UUID.randomUUID();

        FarmSensorDTO body = mock(FarmSensorDTO.class);
        String message = "Sensor assigned";

        when(farmSensorService.assignSensorToFarm(eq(userId), eq(farmUuid), eq(body)))
                .thenReturn(message);

        ResponseEntity<String> response =
                farmSensorController.assignSensor(jwt, farmUuid, body);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isEqualTo(message);
        verify(farmSensorService).assignSensorToFarm(eq(userId), eq(farmUuid), eq(body));
    }

    @Test
    @DisplayName("unassignSensor() returns 200 OK with confirmation message")
    void unassignSensorReturnsOk() {
        String userId = TestFixtures.DEFAULT_KEYCLOAK_ID;
        Jwt jwt = jwtWithSub(userId);
        UUID farmUuid = UUID.randomUUID();
        UUID farmSensorUuid = UUID.randomUUID();

        String message = "Sensor unassigned";

        when(farmSensorService.unassignSensor(eq(userId), eq(farmSensorUuid)))
                .thenReturn(message);

        ResponseEntity<String> response =
                farmSensorController.unassignSensor(jwt, farmUuid, farmSensorUuid);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(message);
        verify(farmSensorService).unassignSensor(eq(userId), eq(farmSensorUuid));
    }
}