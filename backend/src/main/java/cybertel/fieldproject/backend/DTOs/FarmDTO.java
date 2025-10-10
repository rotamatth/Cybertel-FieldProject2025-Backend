package cybertel.fieldproject.backend.DTOs;

import java.math.BigDecimal;

public class FarmDTO {
    private Long id;
    private String name;
    private BigDecimal latitude;
    private BigDecimal longitude;

    public FarmDTO() {}

    public FarmDTO(Long id, String name, BigDecimal latitude, BigDecimal longitude) {
        this.id = id;
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public BigDecimal getLatitude() { return latitude; }
    public BigDecimal getLongitude() { return longitude; }

    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }
}