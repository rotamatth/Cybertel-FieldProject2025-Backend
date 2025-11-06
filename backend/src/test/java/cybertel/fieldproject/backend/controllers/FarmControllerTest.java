package cybertel.fieldproject.backend.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import cybertel.fieldproject.backend.DTOs.FarmDTO;
import cybertel.fieldproject.backend.TestFixtures;
import cybertel.fieldproject.backend.config.SecurityTestConfig;
import cybertel.fieldproject.backend.services.FarmService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = FarmController.class)
@Import(SecurityTestConfig.class)
@ActiveProfiles("test")
@AutoConfigureMockMvc(addFilters = false)
class FarmControllerTest {

    private static final UUID FARM_UUID = UUID.fromString("123e4567-e89b-12d3-a456-426614174222");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private FarmService farmService;

    @Test
    void getFarmsReturnsUserFarms() throws Exception {
        FarmDTO farm = TestFixtures.sampleFarmDto(FARM_UUID, LocalDateTime.parse("2024-01-01T10:15:30"));
        given(farmService.getFarmsByUser(TestFixtures.DEFAULT_KEYCLOAK_ID)).willReturn(List.of(farm));

        mockMvc.perform(get("/users/farms")
                        .with(jwt().jwt(jwt -> jwt.claim("sub", TestFixtures.DEFAULT_KEYCLOAK_ID))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].farmUuid").value(FARM_UUID.toString()))
                .andExpect(jsonPath("$[0].farmName").value(TestFixtures.DEFAULT_FARM_NAME));

        verify(farmService).getFarmsByUser(TestFixtures.DEFAULT_KEYCLOAK_ID);
    }

    @Test
    void getFarmReturnsSingleFarm() throws Exception {
        FarmDTO farm = TestFixtures.sampleFarmDto(FARM_UUID, LocalDateTime.now());
        given(farmService.getFarmByUuid(TestFixtures.DEFAULT_KEYCLOAK_ID, FARM_UUID)).willReturn(farm);

        mockMvc.perform(get("/users/farms/{farmUuid}", FARM_UUID)
                        .with(jwt().jwt(jwt -> jwt.claim("sub", TestFixtures.DEFAULT_KEYCLOAK_ID))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.farmUuid").value(FARM_UUID.toString()));

        verify(farmService).getFarmByUuid(TestFixtures.DEFAULT_KEYCLOAK_ID, FARM_UUID);
    }

    @Test
    void createFarmReturnsCreatedStatus() throws Exception {
        FarmDTO request = TestFixtures.creationRequestDto();
        FarmDTO created = TestFixtures.sampleFarmDto(FARM_UUID, LocalDateTime.now());
        given(farmService.createFarm(eq(TestFixtures.DEFAULT_KEYCLOAK_ID), any(FarmDTO.class))).willReturn(created);

        mockMvc.perform(post("/users/farms")
                        .with(jwt().jwt(jwt -> jwt.claim("sub", TestFixtures.DEFAULT_KEYCLOAK_ID)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.farmUuid").value(FARM_UUID.toString()));

        verify(farmService).createFarm(eq(TestFixtures.DEFAULT_KEYCLOAK_ID), any(FarmDTO.class));
    }

    @Test
    void updateFarmReturnsUpdatedPayload() throws Exception {
        FarmDTO update = TestFixtures.creationRequestDto();
        FarmDTO updated = TestFixtures.sampleFarmDto(FARM_UUID, LocalDateTime.now());
        given(farmService.updateFarm(eq(TestFixtures.DEFAULT_KEYCLOAK_ID), eq(FARM_UUID), any(FarmDTO.class)))
                .willReturn(updated);

        mockMvc.perform(put("/users/farms/{farmUuid}", FARM_UUID)
                        .with(jwt().jwt(jwt -> jwt.claim("sub", TestFixtures.DEFAULT_KEYCLOAK_ID)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.farmUuid").value(FARM_UUID.toString()));

        verify(farmService).updateFarm(eq(TestFixtures.DEFAULT_KEYCLOAK_ID), eq(FARM_UUID), any(FarmDTO.class));
    }

    @Test
    void deleteFarmReturnsSuccessMessage() throws Exception {
        given(farmService.deleteFarm(TestFixtures.DEFAULT_KEYCLOAK_ID, FARM_UUID))
                .willReturn("Farm deleted");

        mockMvc.perform(delete("/users/farms/{farmUuid}", FARM_UUID)
                        .with(jwt().jwt(jwt -> jwt.claim("sub", TestFixtures.DEFAULT_KEYCLOAK_ID))))
                .andExpect(status().isOk())
                .andExpect(content().string("Farm deleted"));

        verify(farmService).deleteFarm(TestFixtures.DEFAULT_KEYCLOAK_ID, FARM_UUID);
    }

    @Test
    void missingSubClaimReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/users/farms")
                        .with(jwt().jwt(jwt -> jwt.claim("preferred_username", "no-sub"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("DELETE /users/farms/{farmUuid} returns 404 when farm not found")
    void deleteFarmNotFound() throws Exception {
        // Arrange
        given(farmService.deleteFarm(eq(TestFixtures.DEFAULT_KEYCLOAK_ID), eq(FARM_UUID)))
                .willThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Farm not found"));

        // Act + Assert
        mockMvc.perform(delete("/users/farms/{farmUuid}", FARM_UUID)
                        .with(jwt().jwt(jwt -> jwt.claim("sub", TestFixtures.DEFAULT_KEYCLOAK_ID))))
                .andExpect(status().isNotFound());
    }

}