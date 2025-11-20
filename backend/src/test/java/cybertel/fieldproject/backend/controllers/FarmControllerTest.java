package cybertel.fieldproject.backend.controllers;

import cybertel.fieldproject.backend.DTOs.FarmDTO;
import cybertel.fieldproject.backend.TestFixtures;
import cybertel.fieldproject.backend.services.FarmService;
import cybertel.fieldproject.backend.support.JwtTestUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class FarmControllerTest {

    private FarmService farmService;
    private FarmController farmController;

    @BeforeEach
    void setUp() {
        farmService = mock(FarmService.class);
        farmController = new FarmController(farmService);
    }

    private Jwt jwtWithSub(String sub) {
        return JwtTestUtils.jwt(builder -> builder.claim("sub", sub));
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // keycloakId() BRANCH COVERAGE
    // ─────────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getFarms() throws IllegalArgumentException when jwt is null")
    void getFarmsThrowsWhenJwtIsNull() {
        assertThatThrownBy(() -> farmController.getFarms(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Missing 'sub' claim");
        verifyNoInteractions(farmService);
    }

    @Test
    @DisplayName("getFarms() throws IllegalArgumentException when 'sub' claim is missing")
    void getFarmsThrowsWhenSubMissing() {
        Jwt jwtWithoutSub = JwtTestUtils.jwt(builder -> {});

        assertThatThrownBy(() -> farmController.getFarms(jwtWithoutSub))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Missing 'sub' claim");

        verifyNoInteractions(farmService);
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // HAPPY PATH TESTS
    // ─────────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getFarms() returns list of farms for authenticated user")
    void getFarmsReturnsUserFarms() {
        String userId = TestFixtures.DEFAULT_KEYCLOAK_ID;
        Jwt jwt = jwtWithSub(userId);

        FarmDTO dto = TestFixtures.sampleFarmDto(UUID.randomUUID(), LocalDateTime.now());

        when(farmService.getFarmsByUser(eq(userId)))
                .thenReturn(List.of(dto));

        ResponseEntity<List<FarmDTO>> response = farmController.getFarms(jwt);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsExactly(dto);
        verify(farmService).getFarmsByUser(eq(userId));
    }

    @Test
    @DisplayName("getFarm() returns farm by UUID for authenticated user")
    void getFarmReturnsSingleFarm() {
        String userId = TestFixtures.DEFAULT_KEYCLOAK_ID;
        Jwt jwt = jwtWithSub(userId);
        UUID farmUuid = UUID.randomUUID();

        FarmDTO dto = TestFixtures.sampleFarmDto(farmUuid, LocalDateTime.now());

        when(farmService.getFarmByUuid(eq(userId), eq(farmUuid)))
                .thenReturn(dto);

        ResponseEntity<FarmDTO> response = farmController.getFarm(jwt, farmUuid);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(dto);
        verify(farmService).getFarmByUuid(eq(userId), eq(farmUuid));
    }

    @Test
    @DisplayName("createFarm() returns 201 Created with new farm")
    void createFarmReturnsCreated() {
        String userId = TestFixtures.DEFAULT_KEYCLOAK_ID;
        Jwt jwt = jwtWithSub(userId);

        FarmDTO request = TestFixtures.creationRequestDto();
        FarmDTO created = TestFixtures.sampleFarmDto(UUID.randomUUID(), LocalDateTime.now());

        when(farmService.createFarm(eq(userId), eq(request)))
                .thenReturn(created);

        ResponseEntity<FarmDTO> response = farmController.createFarm(jwt, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isEqualTo(created);
        verify(farmService).createFarm(eq(userId), eq(request));
    }

    @Test
    @DisplayName("updateFarm() updates and returns an existing farm")
    void updateFarmReturnsUpdated() {
        String userId = TestFixtures.DEFAULT_KEYCLOAK_ID;
        Jwt jwt = jwtWithSub(userId);
        UUID farmUuid = UUID.randomUUID();

        FarmDTO updateDto = TestFixtures.sampleFarmDto(farmUuid, null);
        FarmDTO updatedDto = TestFixtures.sampleFarmDto(farmUuid, LocalDateTime.now());

        when(farmService.updateFarm(eq(userId), eq(farmUuid), eq(updateDto)))
                .thenReturn(updatedDto);

        ResponseEntity<FarmDTO> response = farmController.updateFarm(jwt, farmUuid, updateDto);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(updatedDto);
        verify(farmService).updateFarm(eq(userId), eq(farmUuid), eq(updateDto));
    }

    @Test
    @DisplayName("deleteFarm() deletes a farm and returns success message")
    void deleteFarmReturnsMessage() {
        String userId = TestFixtures.DEFAULT_KEYCLOAK_ID;
        Jwt jwt = jwtWithSub(userId);
        UUID farmUuid = UUID.randomUUID();

        when(farmService.deleteFarm(eq(userId), eq(farmUuid)))
                .thenReturn("Deleted OK");

        ResponseEntity<String> response = farmController.deleteFarm(jwt, farmUuid);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo("Deleted OK");
        verify(farmService).deleteFarm(eq(userId), eq(farmUuid));
    }
}