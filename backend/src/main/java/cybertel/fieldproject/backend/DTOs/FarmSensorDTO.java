package cybertel.fieldproject.backend.DTOs;

import cybertel.fieldproject.backend.entities.FarmSensor;
import java.util.UUID;

/**
 * Immutable DTO used for sensor creation, update, and API responses.
 * Exposes the sensorUuid for frontend identification but ignores it for input on creation.
 *
 */
public record FarmSensorDTO (
        String serialNumber,
        String sensorName,
        UUID farmSensorUuid   // needed for DELETE
) {
    /**
     * Maps an Entity to a DTO (used for all read responses).
     * @param fs FarmSensor entity
     * @return FarmSensorDTO
     * */
    public static FarmSensorDTO from(FarmSensor fs) {
        return new FarmSensorDTO(
                fs.getSensor().getSerialNumber(),
                fs.getSensorName(),
                fs.getFarmSensorUuid()
        );
    }
}