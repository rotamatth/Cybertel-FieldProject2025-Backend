package cybertel.fieldproject.backend.entities;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class FarmSensorTest {

    @Test
    void onCreatePopulatesUuidAndTimestampWhenMissing() {
        Farm farm = createFarm();
        Sensor sensor = createSensor();
        FarmSensor farmSensor = new FarmSensor(farm, sensor, "Soil moisture");

        LocalDateTime before = LocalDateTime.now();
        farmSensor.onCreate();
        LocalDateTime after = LocalDateTime.now();

        assertNotNull(farmSensor.getFarmSensorUuid(), "UUID should be generated on persist");
        assertNotNull(farmSensor.getAssignedAt(), "Assigned timestamp should be generated on persist");
        assertFalse(farmSensor.getAssignedAt().isBefore(before));
        assertFalse(farmSensor.getAssignedAt().isAfter(after));
    }

    @Test
    void onCreateDoesNotOverrideExistingUuidOrTimestamp() throws Exception {
        Farm farm = createFarm();
        Sensor sensor = createSensor();
        FarmSensor farmSensor = new FarmSensor(farm, sensor, "Soil moisture");

        UUID existingUuid = UUID.randomUUID();
        Field uuidField = FarmSensor.class.getDeclaredField("farmSensorUuid");
        uuidField.setAccessible(true);
        uuidField.set(farmSensor, existingUuid);

        LocalDateTime existingTimestamp = LocalDateTime.now().minusDays(2);
        farmSensor.setAssignedAt(existingTimestamp);

        farmSensor.onCreate();

        assertEquals(existingUuid, farmSensor.getFarmSensorUuid(), "Existing UUID should not be replaced");
        assertEquals(existingTimestamp, farmSensor.getAssignedAt(), "Existing timestamp should not be replaced");
    }

    @Test
    void farmRelationshipHelpersMaintainBidirectionalAssociation() throws Exception {
        Farm farm = createFarm();
        Sensor sensor = createSensor();
        FarmSensor assignment = new FarmSensor(farm, sensor, "Weather station");

        farm.addFarmSensor(assignment);

        assertSame(farm, assignment.getFarm(), "Farm should be set on assignment when added");
        assertTrue(fetchFarmSensors(farm).contains(assignment),
                "Assignment should appear in farm collection after add");

        farm.removeFarmSensor(assignment);

        assertNull(assignment.getFarm(), "Farm reference should be cleared when removed");
        assertFalse(fetchFarmSensors(farm).contains(assignment),
                "Assignment should be removed from farm collection");
    }

    private static Farm createFarm() {
        User user = new User("kc-1", "demo", "demo@example.com", "Demo", "User");
        return new Farm(user, "Field A", BigDecimal.ONE, BigDecimal.TEN);
    }

    private static Sensor createSensor() {
        return new Sensor("SN-001", "Model-X", true, BigDecimal.ZERO, BigDecimal.ZERO);
    }

    @SuppressWarnings("unchecked")
    private static List<FarmSensor> fetchFarmSensors(Farm farm) throws Exception {
        Field field = Farm.class.getDeclaredField("farmSensors");
        field.setAccessible(true);
        return (List<FarmSensor>) field.get(farm);
    }
}