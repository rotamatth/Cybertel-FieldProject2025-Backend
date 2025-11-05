package cybertel.fieldproject.backend.DTOs;

import cybertel.fieldproject.backend.TestFixtures;
import cybertel.fieldproject.backend.entities.Farm;
import cybertel.fieldproject.backend.entities.User;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class FarmDTOTest {

    @Test
    void fromEntityReturnsNullWhenEntityIsNull() {
        assertThat(FarmDTO.fromEntity(null)).isNull();
    }

    @Test
    void fromEntityCopiesAllSimpleFields() {
        User owner = TestFixtures.sampleUser();
        Farm farm = TestFixtures.sampleFarm(owner);
        UUID farmUuid = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        LocalDateTime createdAt = LocalDateTime.parse("2024-01-01T12:00:00");
        farm.setFarmUuid(farmUuid);
        ReflectionTestUtils.setField(farm, "createdAt", createdAt);

        FarmDTO dto = FarmDTO.fromEntity(farm);

        assertThat(dto.farmUuid()).isEqualTo(farmUuid);
        assertThat(dto.farmName()).isEqualTo(TestFixtures.DEFAULT_FARM_NAME);
        assertThat(dto.latitude()).isEqualTo(new BigDecimal("12.3456789"));
        assertThat(dto.longitude()).isEqualTo(new BigDecimal("98.7654321"));
        assertThat(dto.createdAt()).isEqualTo(createdAt);
    }

    @Test
    void toNewEntityReturnsNullWhenDtoIsNull() {
        User owner = TestFixtures.sampleUser();
        assertThat(FarmDTO.toNewEntity(owner, null)).isNull();
    }

    @Test
    void toNewEntityUsesDtoValuesAndAssignsOwner() {
        User owner = TestFixtures.sampleUser();
        FarmDTO dto = TestFixtures.creationRequestDto();

        Farm farm = FarmDTO.toNewEntity(owner, dto);

        assertThat(farm.getUser()).isSameAs(owner);
        assertThat(farm.getFarmName()).isEqualTo(dto.farmName());
        assertThat(farm.getLatitude()).isEqualTo(dto.latitude());
        assertThat(farm.getLongitude()).isEqualTo(dto.longitude());
        assertThat(farm.getFarmUuid()).isNotNull();
    }

    @Test
    void applyToEntityIsNoOpForNullParameters() {
        Farm farm = TestFixtures.sampleFarm(TestFixtures.sampleUser());
        FarmDTO.applyToEntity(null, TestFixtures.creationRequestDto());
        FarmDTO.applyToEntity(farm, null);

        assertThat(farm.getFarmName()).isEqualTo(TestFixtures.DEFAULT_FARM_NAME);
    }

    @Test
    void applyToEntityUpdatesMutableFields() {
        Farm farm = TestFixtures.sampleFarm(TestFixtures.sampleUser());
        FarmDTO dto = new FarmDTO(
                UUID.randomUUID(),
                "Updated Farm",
                new BigDecimal("10.0000000"),
                new BigDecimal("20.0000000"),
                LocalDateTime.now()
        );

        FarmDTO.applyToEntity(farm, dto);

        assertThat(farm.getFarmName()).isEqualTo("Updated Farm");
        assertThat(farm.getLatitude()).isEqualTo(new BigDecimal("10.0000000"));
        assertThat(farm.getLongitude()).isEqualTo(new BigDecimal("20.0000000"));
    }
}