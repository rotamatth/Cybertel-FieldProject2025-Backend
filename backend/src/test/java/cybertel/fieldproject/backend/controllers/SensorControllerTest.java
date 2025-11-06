package cybertel.fieldproject.backend.controllers;

import cybertel.fieldproject.backend.DTOs.SensorDTO;
import cybertel.fieldproject.backend.config.SecurityTestConfig;
import cybertel.fieldproject.backend.services.SensorService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for {@link SensorController}, verifying REST endpoint behavior and
 * HTTP response semantics.
 */
@WebMvcTest(controllers = FarmController.class)
@Import(SecurityTestConfig.class)
@ActiveProfiles("test")
@DisplayName("SensorController – REST endpoints")
class SensorControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private SensorService sensorService;

    private static final UUID SENSOR_UUID =
            UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

    private static final SensorDTO SENSOR_DTO = new SensorDTO(
            SENSOR_UUID,
            "SER-1",
            "Model X",
            true,
            BigDecimal.valueOf(12.34),
            BigDecimal.valueOf(56.78),
            LocalDateTime.of(2024, 1, 1, 12, 0)
    );

    private static String authJson() {
        return """
            {
              "serialNumber": "SER-1",
              "model": "Model X",
              "active": true,
              "latitude": 12.34,
              "longitude": 56.78
            }
            """;
    }

    @Test
    @DisplayName("GET /sensors returns list of sensors")
    void getAllSensors() throws Exception {
        when(sensorService.getAllSensors()).thenReturn(List.of(SENSOR_DTO));

        mvc.perform(get("/sensors")
                        .with(SecurityMockMvcRequestPostProcessors.jwt()))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].serialNumber", is("SER-1")));
    }

    @Test
    @DisplayName("GET /sensors/{uuid} returns sensor payload")
    void getSensorByUuid() throws Exception {
        when(sensorService.getByUuid(SENSOR_UUID)).thenReturn(SENSOR_DTO);

        mvc.perform(get("/sensors/{uuid}", SENSOR_UUID)
                        .with(SecurityMockMvcRequestPostProcessors.jwt()))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.sensorUuid", is(SENSOR_UUID.toString())))
                .andExpect(jsonPath("$.model", is("Model X")));
    }

    @Test
    @DisplayName("POST /sensors creates sensor and returns 201")
    void createSensor() throws Exception {
        when(sensorService.create(any(SensorDTO.class))).thenReturn(SENSOR_DTO);

        mvc.perform(post("/sensors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(authJson())
                        .with(SecurityMockMvcRequestPostProcessors.jwt()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.serialNumber", is("SER-1")));
    }

    @Test
    @DisplayName("PUT /sensors/{uuid} updates sensor")
    void updateSensor() throws Exception {
        SensorDTO updated = new SensorDTO(
                SENSOR_UUID,
                "SER-1",
                "Model Y",
                false,
                BigDecimal.valueOf(1),
                BigDecimal.valueOf(2),
                SENSOR_DTO.createdAt()
        );
        when(sensorService.update(eq(SENSOR_UUID), any(SensorDTO.class))).thenReturn(updated);

        mvc.perform(put("/sensors/{uuid}", SENSOR_UUID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(authJson())
                        .with(SecurityMockMvcRequestPostProcessors.jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model", is("Model Y")))
                .andExpect(jsonPath("$.active", is(false)));
    }

    @Test
    @DisplayName("DELETE /sensors/{uuid} returns confirmation message")
    void deleteSensor() throws Exception {
        when(sensorService.delete(SENSOR_UUID))
                .thenReturn("Sensor " + SENSOR_UUID + " deleted successfully");

        mvc.perform(delete("/sensors/{uuid}", SENSOR_UUID)
                        .with(SecurityMockMvcRequestPostProcessors.jwt()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("deleted successfully")));
    }

    @Test
    @DisplayName("Service exceptions translate to HTTP status codes")
    void translatesServiceExceptions() throws Exception {
        when(sensorService.getByUuid(SENSOR_UUID))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

        mvc.perform(get("/sensors/{uuid}", SENSOR_UUID)
                        .with(SecurityMockMvcRequestPostProcessors.jwt()))
                .andExpect(status().isNotFound());
    }
}