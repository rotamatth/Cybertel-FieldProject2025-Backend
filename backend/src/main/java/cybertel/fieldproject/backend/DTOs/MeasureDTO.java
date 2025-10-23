package cybertel.fieldproject.backend.DTOs;

import java.time.LocalDateTime;

public record MeasureDTO (
    String serialNumber,
    String measurementType,
    double value,
    LocalDateTime recordedAt
) {}