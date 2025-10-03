package cybertel.fieldproject.backend.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class SensorDataDto {

    private Long id;

    @NotNull
    private Double value;

    private LocalDateTime timestamp;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Double getValue() {
        return value;
    }

    public void setValue(Double value) {
        this.value = value;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
