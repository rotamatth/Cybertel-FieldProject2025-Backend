package cybertel.fieldproject.backend.DTOs;

import cybertel.fieldproject.backend.entities.NotificationSeverity;

import java.math.BigDecimal;
import java.time.LocalDateTime;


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
 */
public record PinPointDTO(
        NotificationSeverity severity,
        String sensorId, //sensorId is the serialNUmber of the sensor
        String sensorName,
        BigDecimal latitude,
        BigDecimal longitude,
        LocalDateTime lastUpdate //last measurement received
) {
}
