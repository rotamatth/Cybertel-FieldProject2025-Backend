package cybertel.fieldproject.backend.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "measurement_types")
public class MeasurementType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "measurement_type_id")
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(length = 50)
    private String unit;

    // Constructors
    public MeasurementType() {}

    public MeasurementType(String name, String unit) {
        this.name = name;
        this.unit = unit;
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
}