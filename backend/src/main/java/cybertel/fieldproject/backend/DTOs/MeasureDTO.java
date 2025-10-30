package cybertel.fieldproject.backend.DTOs;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Immutable Data Transfer Object for sensor measurement data.

 * Represents a single measurement sent from a sensor device, containing
 * information about the sensor, measurement type, value, and timestamp.
 * Used for communication between the MQTT bridge, REST controllers,
 * and backend services.
 *
 * @param serialNumber    UUID string identifying the sensor that produced the measurement
 * @param measurementType name of the measurement type (e.g. "temperature", "humidity", "ph")
 * @param value           numeric measurement value reported by the sensor
 * @param unit            string representing the unit of the measure
 * @param recordedAt      timestamp when the measurement was recorded; may be null if automatically generated
 */
public record MeasureDTO(
        String serialNumber,
        String measurementType,
        BigDecimal value,
        String unit,
        LocalDateTime recordedAt
) {}