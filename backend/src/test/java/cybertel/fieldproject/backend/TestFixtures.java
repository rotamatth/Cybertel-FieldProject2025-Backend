package cybertel.fieldproject.backend;

import cybertel.fieldproject.backend.DTOs.FarmDTO;
import cybertel.fieldproject.backend.entities.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Shared factory methods for creating test entities and DTOs.
 * Keeping fixtures in a single place avoids duplication across unit tests.
 */
public final class TestFixtures {

    public static final String DEFAULT_KEYCLOAK_ID = "keycloak-user-123";
    public static final String DEFAULT_FARM_NAME = "Coffee Farm";

    private TestFixtures() {
        // utility class
    }

    public static User sampleUser() {
        return new User(
                DEFAULT_KEYCLOAK_ID,
                "farmer.jane",
                "farmer.jane@example.com",
                "Jane",
                "Doe"
        );
    }

    public static Farm sampleFarm(User owner) {
        return new Farm(
                owner,
                DEFAULT_FARM_NAME,
                new BigDecimal("12.3456789"),
                new BigDecimal("98.7654321")
        );
    }

    public static FarmDTO sampleFarmDto(UUID farmUuid, LocalDateTime createdAt) {
        return new FarmDTO(
                farmUuid,
                DEFAULT_FARM_NAME,
                new BigDecimal("12.3456789"),
                new BigDecimal("98.7654321"),
                createdAt
        );
    }

    public static FarmDTO creationRequestDto() {
        return new FarmDTO(
                null,
                DEFAULT_FARM_NAME,
                new BigDecimal("12.3456789"),
                new BigDecimal("98.7654321"),
                null
        );
    }

    public static Sensor sampleSensor(String serial) {
        return new Sensor(
                serial,
                "SoilMoisture-1",
                true,
                new BigDecimal("12.3456789"),
                new BigDecimal("98.7654321")
        );
    }

    public static MeasurementType sampleMeasurementType() {
        MeasurementType type = new MeasurementType();
        type.setId(1L);
        type.setName("Temperature");
        type.setUnit("°C");
        type.setSensorType(SoilSensorType.TEMP);
        return type;
    }
}