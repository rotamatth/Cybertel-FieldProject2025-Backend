package cybertel.fieldproject.backend.entities;

import cybertel.fieldproject.backend.TestFixtures;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class FarmTest {

    // -------------------------------------------------------------------------
    // Constructor and basic fields
    // -------------------------------------------------------------------------

    @Test
    void constructorGeneratesUuidAndBindsOwner() {
        User owner = TestFixtures.sampleUser();

        Farm farm = TestFixtures.sampleFarm(owner);

        assertThat(farm.getFarmUuid()).isNotNull();
        assertThat(farm.getUser()).isSameAs(owner);
        assertThat(farm.getFarmName()).isEqualTo(TestFixtures.DEFAULT_FARM_NAME);
        assertThat(farm.getLatitude()).isEqualTo(new BigDecimal("12.3456789"));
        assertThat(farm.getLongitude()).isEqualTo(new BigDecimal("98.7654321"));

        // Before JPA persist hook
        assertThat(farm.getId()).isNull();
        assertThat(farm.getCreatedAt()).isNull();
    }

    @Test
    void farmUuidCanBeOverriddenForPersistence() {
        Farm farm = TestFixtures.sampleFarm(TestFixtures.sampleUser());
        UUID forced = UUID.fromString("123e4567-e89b-12d3-a456-556642440000");

        farm.setFarmUuid(forced);

        assertThat(farm.getFarmUuid()).isEqualTo(forced);
    }

    // -------------------------------------------------------------------------
    // PrePersist lifecycle tests
    // -------------------------------------------------------------------------

    @Test
    void onCreatePopulatesMissingUuidAndCreatedAt() {
        Farm farm = TestFixtures.sampleFarm(TestFixtures.sampleUser());

        ReflectionTestUtils.setField(farm, "farmUuid", null);
        ReflectionTestUtils.setField(farm, "createdAt", null);

        farm.onCreate();

        assertThat(farm.getFarmUuid()).isNotNull();
        assertThat(farm.getCreatedAt()).isNotNull();
    }

    @Test
    void onCreateDoesNotOverrideExplicitlySetFields() {
        Farm farm = TestFixtures.sampleFarm(TestFixtures.sampleUser());

        UUID uuid = UUID.randomUUID();
        LocalDateTime ts = LocalDateTime.parse("2024-01-01T09:00:00");

        ReflectionTestUtils.setField(farm, "farmUuid", uuid);
        ReflectionTestUtils.setField(farm, "createdAt", ts);

        farm.onCreate();

        assertThat(farm.getFarmUuid()).isEqualTo(uuid);
        assertThat(farm.getCreatedAt()).isEqualTo(ts);
    }

    // -------------------------------------------------------------------------
    // Bidirectional farm-sensor relationship
    // -------------------------------------------------------------------------

    @Test
    void addAndRemoveFarmSensorMaintainBidirectionalLink() {
        Farm farm = TestFixtures.sampleFarm(TestFixtures.sampleUser());
        FarmSensor fs =
                new FarmSensor(farm, TestFixtures.sampleSensor("sensor-001"), "Soil Sensor");

        farm.addFarmSensor(fs);
        assertThat(fs.getFarm()).isSameAs(farm);

        farm.removeFarmSensor(fs);
        assertThat(fs.getFarm()).isNull();
    }

    // -------------------------------------------------------------------------
    // recomputeCoordinatesFromSensors() – full branch coverage
    // -------------------------------------------------------------------------

    @Test
    void recomputeCoordinatesDoesNothingIfNoSensors() {
        Farm farm = TestFixtures.sampleFarm(TestFixtures.sampleUser());

        BigDecimal latBefore = farm.getLatitude();
        BigDecimal lonBefore = farm.getLongitude();

        farm.recomputeCoordinatesFromSensors();

        assertThat(farm.getLatitude()).isEqualTo(latBefore);
        assertThat(farm.getLongitude()).isEqualTo(lonBefore);
    }

    @Test
    void recomputeCoordinatesSkipsInvalidSensors() {
        Farm farm = TestFixtures.sampleFarm(TestFixtures.sampleUser());

        // Sensor with null coordinates → should be ignored
        Sensor invalid = new Sensor("X", "m", true, null, null);
        farm.addFarmSensor(new FarmSensor(farm, invalid, "bad"));

        farm.recomputeCoordinatesFromSensors();

        // No valid sensors → coordinates unchanged
        assertThat(farm.getLatitude()).isEqualTo(new BigDecimal("12.3456789"));
        assertThat(farm.getLongitude()).isEqualTo(new BigDecimal("98.7654321"));
    }

    @Test
    void recomputeCoordinatesFromSingleSensor() {
        Farm farm = TestFixtures.sampleFarm(TestFixtures.sampleUser());

        Sensor valid = TestFixtures.sampleSensor("sensor1");
        farm.addFarmSensor(new FarmSensor(farm, valid, "x"));

        farm.recomputeCoordinatesFromSensors();

        assertThat(farm.getLatitude()).isEqualTo(valid.getLatitude());
        assertThat(farm.getLongitude()).isEqualTo(valid.getLongitude());
    }

    @Test
    void recomputeCoordinatesFromMultipleSensors() {
        Farm farm = TestFixtures.sampleFarm(TestFixtures.sampleUser());

        Sensor s1 = new Sensor("A", "m", true,
                new BigDecimal("10.0000000"),
                new BigDecimal("20.0000000"));

        Sensor s2 = new Sensor("B", "m", true,
                new BigDecimal("14.0000000"),
                new BigDecimal("30.0000000"));

        farm.addFarmSensor(new FarmSensor(farm, s1, "A"));
        farm.addFarmSensor(new FarmSensor(farm, s2, "B"));

        farm.recomputeCoordinatesFromSensors();

        assertThat(farm.getLatitude())
                .isEqualTo(new BigDecimal("12.0000000").setScale(7, RoundingMode.HALF_UP));

        assertThat(farm.getLongitude())
                .isEqualTo(new BigDecimal("25.0000000").setScale(7, RoundingMode.HALF_UP));
    }
}