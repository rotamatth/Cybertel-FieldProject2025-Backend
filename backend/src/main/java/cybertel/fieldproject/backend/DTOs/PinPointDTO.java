package cybertel.fieldproject.backend.DTOs;

import cybertel.fieldproject.backend.entities.NotificationSeverity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;


/**
 * DTO representing a sensor's map position and status.
 * Contains severity, sensor identifiers, coordinates, and the last update time.
 *
 * @param severity highest notification severity for the sensor
 * @param sensorId serial number of the sensor
 * @param sensorName display name assigned to the sensor
 * @param latitude sensor latitude
 * @param longitude sensor longitude
 * @param lastUpdate timestamp of the latest measurement
 * @param farmUuid UUID of the farm the sensor is assigned to
 * @param farmLatitude latitude coordinate of the farm
 * @param farmLongitude longitude coordinate of the farm
 * @param farmName name of the farm
 */
public record PinPointDTO(
        NotificationSeverity severity,
        String sensorId,
        String sensorName,
        BigDecimal latitude,
        BigDecimal longitude,
        LocalDateTime lastUpdate,
        UUID farmUuid,
        BigDecimal farmLatitude,
        BigDecimal farmLongitude,
        String farmName
) {
}
