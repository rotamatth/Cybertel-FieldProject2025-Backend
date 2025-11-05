package cybertel.fieldproject.backend.services;

import cybertel.fieldproject.backend.DTOs.FarmDTO;
import cybertel.fieldproject.backend.TestFixtures;
import cybertel.fieldproject.backend.entities.Farm;
import cybertel.fieldproject.backend.entities.User;
import cybertel.fieldproject.backend.repositories.FarmRepository;
import cybertel.fieldproject.backend.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FarmServiceTest {

    private static final UUID FARM_UUID = UUID.fromString("123e4567-e89b-12d3-a456-426614174111");

    @Mock
    private FarmRepository farmRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private FarmService farmService;

    private User owner;
    private Farm farm;

    @BeforeEach
    void setUp() {
        owner = TestFixtures.sampleUser();
        farm = TestFixtures.sampleFarm(owner);
        farm.setFarmUuid(FARM_UUID);
        ReflectionTestUtils.setField(farm, "createdAt", java.time.LocalDateTime.parse("2024-01-02T09:30:00"));
    }

    @Test
    void getFarmsByUserReturnsMappedDTOs() {
        given(farmRepository.findByUser_KeycloakId(TestFixtures.DEFAULT_KEYCLOAK_ID))
                .willReturn(List.of(farm));

        List<FarmDTO> farms = farmService.getFarmsByUser(TestFixtures.DEFAULT_KEYCLOAK_ID);

        assertThat(farms).hasSize(1);
        assertThat(farms.getFirst().farmUuid()).isEqualTo(FARM_UUID);
        verify(farmRepository).findByUser_KeycloakId(TestFixtures.DEFAULT_KEYCLOAK_ID);
    }

    @Test
    void getFarmByUuidThrowsWhenNotOwned() {
        given(farmRepository.findByFarmUuidAndUser_KeycloakId(FARM_UUID, TestFixtures.DEFAULT_KEYCLOAK_ID))
                .willReturn(Optional.empty());

        assertThatThrownBy(() -> farmService.getFarmByUuid(TestFixtures.DEFAULT_KEYCLOAK_ID, FARM_UUID))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Farm not found")
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void getFarmByUuidReturnsDtoWhenOwned() {
        given(farmRepository.findByFarmUuidAndUser_KeycloakId(FARM_UUID, TestFixtures.DEFAULT_KEYCLOAK_ID))
                .willReturn(Optional.of(farm));

        FarmDTO dto = farmService.getFarmByUuid(TestFixtures.DEFAULT_KEYCLOAK_ID, FARM_UUID);

        assertThat(dto.farmUuid()).isEqualTo(FARM_UUID);
        verify(farmRepository).findByFarmUuidAndUser_KeycloakId(FARM_UUID, TestFixtures.DEFAULT_KEYCLOAK_ID);
    }

    @Test
    void createFarmThrowsWhenUserMissing() {
        given(userRepository.findByKeycloakId(TestFixtures.DEFAULT_KEYCLOAK_ID))
                .willReturn(Optional.empty());

        assertThatThrownBy(() -> farmService.createFarm(TestFixtures.DEFAULT_KEYCLOAK_ID, TestFixtures.creationRequestDto()))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void createFarmPersistsEntityAndReturnsDto() {
        FarmDTO request = TestFixtures.creationRequestDto();
        given(userRepository.findByKeycloakId(TestFixtures.DEFAULT_KEYCLOAK_ID))
                .willReturn(Optional.of(owner));
        given(farmRepository.save(any(Farm.class))).willAnswer(invocation -> {
            Farm saved = invocation.getArgument(0);
            saved.setFarmUuid(FARM_UUID);
            ReflectionTestUtils.setField(saved, "createdAt", java.time.LocalDateTime.parse("2024-01-03T11:45:00"));
            return saved;
        });

        FarmDTO response = farmService.createFarm(TestFixtures.DEFAULT_KEYCLOAK_ID, request);

        assertThat(response.farmUuid()).isEqualTo(FARM_UUID);
        verify(farmRepository).save(any(Farm.class));
    }

    @Test
    void updateFarmThrowsWhenNotOwned() {
        given(farmRepository.findByFarmUuidAndUser_KeycloakId(FARM_UUID, TestFixtures.DEFAULT_KEYCLOAK_ID))
                .willReturn(Optional.empty());

        assertThatThrownBy(() -> farmService.updateFarm(TestFixtures.DEFAULT_KEYCLOAK_ID, FARM_UUID, TestFixtures.creationRequestDto()))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void updateFarmAppliesChangesAndSaves() {
        given(farmRepository.findByFarmUuidAndUser_KeycloakId(FARM_UUID, TestFixtures.DEFAULT_KEYCLOAK_ID))
                .willReturn(Optional.of(farm));
        given(farmRepository.save(farm)).willReturn(farm);
        FarmDTO updateDto = new FarmDTO(
                FARM_UUID,
                "Updated Name",
                new java.math.BigDecimal("1.0000000"),
                new java.math.BigDecimal("2.0000000"),
                null
        );

        FarmDTO response = farmService.updateFarm(TestFixtures.DEFAULT_KEYCLOAK_ID, FARM_UUID, updateDto);

        assertThat(response.farmName()).isEqualTo("Updated Name");
        assertThat(farm.getLatitude()).isEqualTo(new java.math.BigDecimal("1.0000000"));
        assertThat(farm.getLongitude()).isEqualTo(new java.math.BigDecimal("2.0000000"));
        verify(farmRepository).save(farm);
    }

    @Test
    void deleteFarmThrowsWhenNotOwned() {
        given(farmRepository.findByFarmUuidAndUser_KeycloakId(FARM_UUID, TestFixtures.DEFAULT_KEYCLOAK_ID))
                .willReturn(Optional.empty());

        assertThatThrownBy(() -> farmService.deleteFarm(TestFixtures.DEFAULT_KEYCLOAK_ID, FARM_UUID))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void deleteFarmRemovesEntityAndReturnsConfirmationMessage() {
        given(farmRepository.findByFarmUuidAndUser_KeycloakId(FARM_UUID, TestFixtures.DEFAULT_KEYCLOAK_ID))
                .willReturn(Optional.of(farm));

        String result = farmService.deleteFarm(TestFixtures.DEFAULT_KEYCLOAK_ID, FARM_UUID);

        assertThat(result).contains(TestFixtures.DEFAULT_FARM_NAME);
        verify(farmRepository).delete(farm);
    }

    @Test
    @DisplayName("deleteFarm throws NOT_FOUND when farm does not exist or is not owned")
    void deleteFarmNotFound() {
        given(farmRepository.findByFarmUuidAndUser_KeycloakId(FARM_UUID, TestFixtures.DEFAULT_KEYCLOAK_ID))
                .willReturn(Optional.empty());

        assertThatThrownBy(() -> farmService.deleteFarm(TestFixtures.DEFAULT_KEYCLOAK_ID, FARM_UUID))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Farm not found")
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);

        verify(farmRepository, never()).delete(any());
    }

}