package cybertel.fieldproject.backend.DTOs;

import cybertel.fieldproject.backend.entities.Farm;
import cybertel.fieldproject.backend.entities.FarmSensor;
import cybertel.fieldproject.backend.entities.Sensor;
import cybertel.fieldproject.backend.entities.User;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class FarmSensorDTOTest {

    @Test
    void fromMapsNestedFarmSensorEntity() {
        User user = new User("kc-123", "username", "user@example.com", "First", "Last");
        Farm farm = new Farm(user, "Blue Field", BigDecimal.ZERO, BigDecimal.ZERO);
        Sensor sensor = new Sensor("SN-200", "Model-Y", true, BigDecimal.ONE, BigDecimal.TEN);
        FarmSensor farmSensor = new FarmSensor(farm, sensor, "Irrigation sensor");
        farmSensor.setAssignedAt(LocalDateTime.now());
        farmSensor.onCreate();

        FarmSensorDTO dto = FarmSensorDTO.from(farmSensor);

        assertEquals(sensor.getSerialNumber(), dto.serialNumber());
        assertEquals("Irrigation sensor", dto.sensorName());
        assertEquals(farmSensor.getFarmSensorUuid(), dto.farmSensorUuid());
    }

    @Test
    void recordPreservesExplicitValues() {
        UUID uuid = UUID.randomUUID();
        FarmSensorDTO dto = new FarmSensorDTO("SN-300", "Soil probe", uuid);

        assertEquals("SN-300", dto.serialNumber());
        assertEquals("Soil probe", dto.sensorName());
        assertEquals(uuid, dto.farmSensorUuid());
    }
}