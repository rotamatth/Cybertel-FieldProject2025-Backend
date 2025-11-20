package cybertel.fieldproject.backend.controllers;

import cybertel.fieldproject.backend.DTOs.SensorDTO;
import cybertel.fieldproject.backend.DTOs.PinPointDTO;
import cybertel.fieldproject.backend.config.SecurityTestConfig;
import cybertel.fieldproject.backend.entities.NotificationSeverity;
import cybertel.fieldproject.backend.entities.Sensor;
import cybertel.fieldproject.backend.services.SensorService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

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

@WebMvcTest(controllers = SensorController.class)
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

    private static PinPointDTO pin() {
        return new PinPointDTO(
                NotificationSeverity.SUCCESS,                                                   // severity
                "SER-1",                                                                        // sensorId
                "Sensor Name",                                                                  // sensorName
                BigDecimal.valueOf(12.34),                                                      // latitude
                BigDecimal.valueOf(56.78),                                                      // longitude
                LocalDateTime.of(2024, 1, 1, 12, 0),       // lastUpdate
                UUID.fromString("5f1d2c74-8b32-4aa1-9c1d-2b7f9e6e3f11"),                  // farmUuid
                BigDecimal.valueOf(11.11),                                                      // farmLatitude
                BigDecimal.valueOf(22.22),                                                      // farmLongitude
                "Farm A"                                                                        // farmName
        );
    }

    private static Sensor entity() {
        Sensor s = new Sensor(
                "SER-1",
                "Model X",
                true,
                BigDecimal.valueOf(12.34),
                BigDecimal.valueOf(56.78)
        );
        s.setSensorUuid(SENSOR_UUID);
        s.setCreatedAt(LocalDateTime.of(2024, 1, 1, 12, 0));
        return s;
    }

    private static String json() {
        return """
        {
          "sensorUuid": null,
          "serialNumber": "SER-1",
          "name": "Sensor Name",
          "severity": "SUCCESS",
          "model": "Model X",
          "active": true,
          "latitude": 12.34,
          "longitude": 56.78,
          "createdAt": null
        }
        """;
    }

    @Test
    @DisplayName("GET /sensors/me – returns all sensors for user")
    void getSensorsByUser() throws Exception {
        when(sensorService.getSensorsByUser("user-1"))
                .thenReturn(List.of(pin()));

        mvc.perform(get("/sensors/me")
                        .with(SecurityMockMvcRequestPostProcessors.jwt().jwt(jwt -> jwt.claim("sub", "user-1"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sensorId", is("SER-1")));
    }

    @Test
    @DisplayName("POST /sensors – creates sensor")
    void createSensor() throws Exception {
        when(sensorService.create(any(SensorDTO.class)))
                .thenReturn(entity());

        mvc.perform(post("/sensors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json())
                        .with(SecurityMockMvcRequestPostProcessors.jwt().jwt(jwt -> jwt.claim("sub", "user-1"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.serialNumber", is("SER-1")));
    }

    @Test
    @DisplayName("PUT /sensors/{uuid} – updates sensor")
    void updateSensor() throws Exception {
        Sensor updated = entity();
        updated.setModel("Model Y");
        updated.setActive(false);

        when(sensorService.update(eq(SENSOR_UUID), any(SensorDTO.class)))
                .thenReturn(updated);

        mvc.perform(put("/sensors/{uuid}", SENSOR_UUID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json())
                        .with(SecurityMockMvcRequestPostProcessors.jwt()
                                .jwt(jwt -> jwt.claim("sub", "user-1"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model", is("Model Y")))
                .andExpect(jsonPath("$.active", is(false)));
    }


    @Test
    @DisplayName("DELETE /sensors/{uuid} – deletes sensor")
    void deleteSensor() throws Exception {
        when(sensorService.delete(SENSOR_UUID))
                .thenReturn("Sensor deleted");

        mvc.perform(delete("/sensors/{uuid}", SENSOR_UUID)
                        .with(SecurityMockMvcRequestPostProcessors.jwt().jwt(jwt -> jwt.claim("sub", "user-1"))))
                .andExpect(status().isNoContent());
    }
}