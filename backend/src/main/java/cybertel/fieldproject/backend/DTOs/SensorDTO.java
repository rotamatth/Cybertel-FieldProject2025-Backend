package cybertel.fieldproject.backend.DTOs;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Immutable DTO used for sensor creation and update requests.
 */
public record SensorDTO (
        String serialNumber,
        String model,
        boolean active,
        BigDecimal latitude,
        BigDecimal longitude,
        LocalDateTime createdAt
) {}