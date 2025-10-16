package cybertel.fieldproject.backend.DTOs;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO for Farm entity
 * */
public record FarmDTO (
        UUID farm_uuid,
        String name,
        BigDecimal latitude,
        BigDecimal longitude
)
{}
