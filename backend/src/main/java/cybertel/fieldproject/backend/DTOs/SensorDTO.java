package cybertel.fieldproject.backend.DTOs;

import cybertel.fieldproject.backend.entities.NotificationSeverity;
import cybertel.fieldproject.backend.entities.Sensor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Immutable DTO used for sensor creation, update, and API responses.
 * Exposes the sensorUuid for frontend identification but ignores it for input on creation.
 */
public record SensorDTO(
        UUID sensorUuid,
        String serialNumber,
        String name,
        NotificationSeverity severity,
        String model,
        boolean active,
        BigDecimal latitude,
        BigDecimal longitude,
        LocalDateTime createdAt
) {
    /** Maps an Entity to a DTO (used for all read responses).
     * @param s Sensor entity
     * @return SensorDTO
     * */
    public static SensorDTO fromEntity(Sensor s, String sensorName, NotificationSeverity severity) {
        if (s == null) return null;
        return new SensorDTO(
                s.getSensorUuid(),
                s.getSerialNumber(),
                sensorName,
                severity,
                s.getModel(),
                s.isActive(),
                s.getLatitude(),
                s.getLongitude(),
                s.getCreatedAt()
        );
    }

    /** Creates a new Entity from a DTO (used for POST/create only).
     * The createdAt and sensorUuid are handled by @PrePersist in Sensor entity
     * @param dto SensorDTO
     * @return Sensor entity
     * */
    public static Sensor toNewEntity(SensorDTO dto) {
        if (dto == null) return null;
        return new Sensor(
                dto.serialNumber(),
                dto.model(),
                dto.active(),
                dto.latitude(),
                dto.longitude()
        );
    }

    /** Applies update values from DTO to an existing Entity (PUT/update).
     * Important: do NOT overwrite serialNumber, sensorUuid, or createdAt
     *
     * @param target Sensor entity
     * @param dto SensorDTO containing updates
     * */
    public static void applyToEntity(Sensor target, SensorDTO dto) {
        if (target == null || dto == null) return;
        target.setModel(dto.model());
        target.setActive(dto.active());
        target.setLatitude(dto.latitude());
        target.setLongitude(dto.longitude());
    }
}