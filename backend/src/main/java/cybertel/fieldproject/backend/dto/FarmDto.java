package cybertel.fieldproject.backend.dto;

import jakarta.validation.constraints.NotBlank;

public class FarmDto {

    private Long id;

    @NotBlank
    private String name;

    @NotBlank
    private String location;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }
}
