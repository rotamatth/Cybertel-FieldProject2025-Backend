package cybertel.fieldproject.backend.DTOs;

import cybertel.fieldproject.backend.entities.Farm;
import cybertel.fieldproject.backend.entities.User;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Data Transfer Object for Farm entities.
 * Used for creation, update, and API responses.
 */
public record FarmDTO(
        UUID farmUuid,
        String farmName,
        BigDecimal latitude,
        BigDecimal longitude,
        LocalDateTime createdAt
) {
    /** Maps a Farm entity to a DTO.
     * @param farm Farm entity
     * @return FarmDTO
     * */
    public static FarmDTO fromEntity(Farm farm) {
        if (farm == null) return null;
        return new FarmDTO(
                farm.getFarmUuid(),
                farm.getFarmName(),
                farm.getLatitude(),
                farm.getLongitude(),
                farm.getCreatedAt()
        );
    }

    /**
     * Creates a new Farm entity from this DTO.
     * NOTE: Farm's no-args ctor is protected, so we must call the public ctor.
     * @param owner the User who owns this Farm
     * @param dto FarmDTO containing data
     * @return New Farm entity
     */
    public static Farm toNewEntity(User owner, FarmDTO dto) {
        if (dto == null) return null;
        return new Farm(
                owner,
                dto.farmName(),
                dto.latitude(),
                dto.longitude()
        );
    }

    /** Applies updates from DTO to an existing Farm entity.
     * @param target Farm entity
     * @param dto FarmDTO containing updates
     * */
    public static void applyToEntity(Farm target, FarmDTO dto) {
        if (target == null || dto == null) return;
        target.setFarmName(dto.farmName() == null || dto.farmName().isEmpty()? target.getFarmName(): dto.farmName());
        target.setLatitude(dto.latitude() == null? target.getLatitude(): dto.latitude());
        target.setLongitude(dto.longitude() == null? target.getLongitude(): dto.longitude());
    }
}