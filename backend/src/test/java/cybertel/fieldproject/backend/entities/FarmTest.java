package cybertel.fieldproject.backend.entities;

import cybertel.fieldproject.backend.TestFixtures;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class FarmTest {

    @Test
    void constructorGeneratesUuidAndBindsOwner() {
        User owner = TestFixtures.sampleUser();

        Farm farm = TestFixtures.sampleFarm(owner);

        assertThat(farm.getFarmUuid()).isNotNull();
        assertThat(farm.getUser()).isSameAs(owner);
        assertThat(farm.getFarmName()).isEqualTo(TestFixtures.DEFAULT_FARM_NAME);
        assertThat(farm.getLatitude()).isEqualTo(new BigDecimal("12.3456789"));
        assertThat(farm.getLongitude()).isEqualTo(new BigDecimal("98.7654321"));
    }

    @Test
    void farmUuidCanBeOverriddenForPersistence() {
        Farm farm = TestFixtures.sampleFarm(TestFixtures.sampleUser());
        UUID persistedUuid = UUID.fromString("123e4567-e89b-12d3-a456-556642440000");

        farm.setFarmUuid(persistedUuid);

        assertThat(farm.getFarmUuid()).isEqualTo(persistedUuid);
    }

    @Test
    void addAndRemoveFarmSensorMaintainBidirectionalRelationship() {
        Farm farm = TestFixtures.sampleFarm(TestFixtures.sampleUser());
        FarmSensor farmSensor = new FarmSensor(null, TestFixtures.sampleSensor("sensor-001"), "Soil Sensor");

        farm.addFarmSensor(farmSensor);
        assertThat(farmSensor.getFarm()).isSameAs(farm);

        farm.removeFarmSensor(farmSensor);
        assertThat(farmSensor.getFarm()).isNull();
    }

    @Test
    void createdAtCanBeInjectedByLifecycleHook() {
        Farm farm = TestFixtures.sampleFarm(TestFixtures.sampleUser());
        UUID persistedUuid = UUID.randomUUID();
        farm.setFarmUuid(persistedUuid);

        ReflectionTestUtils.setField(farm, "createdAt", java.time.LocalDateTime.parse("2024-01-01T10:15:30"));

        assertThat(farm.getFarmUuid()).isEqualTo(persistedUuid);
        assertThat(farm.getCreatedAt()).isEqualTo(java.time.LocalDateTime.parse("2024-01-01T10:15:30"));
    }
}