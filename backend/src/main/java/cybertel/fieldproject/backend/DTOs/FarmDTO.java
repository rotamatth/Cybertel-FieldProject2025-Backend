package cybertel.fieldproject.backend.DTOs;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO for Farm entity
 * @param farm_uuid UUID of farm
 * @param name Name of farm
 * @param latitude Latitude of farm
 * @param longitude Longitude of farm
 * */
public record FarmDTO (
        UUID farm_uuid,
        String name,
        BigDecimal latitude,
        BigDecimal longitude
)
{}
