package cybertel.fieldproject.backend.controllers;

import cybertel.fieldproject.backend.DTOs.FarmSensorDTO;
import cybertel.fieldproject.backend.config.SecurityTestConfig;
import cybertel.fieldproject.backend.services.FarmSensorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = FarmController.class)
@Import(SecurityTestConfig.class)
@ActiveProfiles("test")
class FarmSensorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FarmSensorService farmSensorService;

    @Test
    void getFarmSensorsReturnsDtoList() throws Exception {
        UUID farmUuid = UUID.randomUUID();
        UUID farmSensorUuid = UUID.randomUUID();
        List<FarmSensorDTO> DTOs = List.of(new FarmSensorDTO("SN-100", "Probe", farmSensorUuid));
        when(farmSensorService.getSensorsByFarm(eq("kc-user"), eq(farmUuid))).thenReturn(DTOs);

        mockMvc.perform(get("/farms/{farmUuid}/sensors", farmUuid)
                        .with(jwt().jwt(jwt -> jwt.claim("sub", "kc-user"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].serialNumber").value("SN-100"))
                .andExpect(jsonPath("$[0].sensorName").value("Probe"))
                .andExpect(jsonPath("$[0].farmSensorUuid").value(farmSensorUuid.toString()));
    }

    @Test
    void assignSensorReturnsCreated() throws Exception {
        UUID farmUuid = UUID.randomUUID();
        FarmSensorDTO request = new FarmSensorDTO("SN-200", "Probe", null);
        when(farmSensorService.assignSensorToFarm(eq("kc-user"), eq(farmUuid), eq(request)))
                .thenReturn("Sensor 'SN-200' assigned successfully to farm " + farmUuid);

        mockMvc.perform(post("/farms/{farmUuid}/sensors/pair_sensor", farmUuid)
                        .with(jwt().jwt(jwt -> jwt.claim("sub", "kc-user")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"serialNumber\":\"SN-200\",\"sensorName\":\"Probe\"}"))
                .andExpect(status().isCreated())
                .andExpect(content().string("Sensor 'SN-200' assigned successfully to farm " + farmUuid));
    }

    @Test
    void assignSensorPropagatesConflictFromService() throws Exception {
        UUID farmUuid = UUID.randomUUID();
        when(farmSensorService.assignSensorToFarm(eq("kc-user"), eq(farmUuid), any(FarmSensorDTO.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "Sensor already assigned"));

        mockMvc.perform(post("/farms/{farmUuid}/sensors/pair_sensor", farmUuid)
                        .with(jwt().jwt(jwt -> jwt.claim("sub", "kc-user")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"serialNumber\":\"SN-200\",\"sensorName\":\"Probe\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void unassignSensorReturnsOk() throws Exception {
        UUID farmUuid = UUID.randomUUID();
        UUID assignmentUuid = UUID.randomUUID();
        when(farmSensorService.unassignSensor("kc-user", assignmentUuid))
                .thenReturn("Sensor unassigned successfully (assignment: " + assignmentUuid + ")");

        mockMvc.perform(delete("/farms/{farmUuid}/sensors/{assignmentUuid}", farmUuid, assignmentUuid)
                        .with(jwt().jwt(jwt -> jwt.claim("sub", "kc-user"))))
                .andExpect(status().isOk())
                .andExpect(content().string("Sensor unassigned successfully (assignment: " + assignmentUuid + ")"));
    }

    @Test
    void requestsWithoutJwtAreRejected() throws Exception {
        mockMvc.perform(get("/farms/{farmUuid}/sensors", UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
    }
}