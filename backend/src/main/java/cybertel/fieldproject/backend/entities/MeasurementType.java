package cybertel.fieldproject.backend.entities;

import jakarta.persistence.*;

/**
 * Represents a type of measurement that a sensor can produce,
 * such as temperature, humidity, pH, or salinity.
 * Each MeasurementType defines a human-readable name and the
 * corresponding physical unit (e.g., °C, %, pH, µS/cm).
 */
@Entity
@Table(name = "measurement_types")
public class MeasurementType {

    /**
     * Unique identifier for the measurement type.
     * */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "measurement_type_id")
    private Long id;

    /**
     * Descriptive name of the measurement type (e.g., "Temperature", "Humidity").
     * */
    @Column(nullable = false, unique = true, length = 100)
    private String name;

    /**
     * Type of sensor that produces this measurement type.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "topic", length = 100)
    private SoilSensorType sensorType;

    /**
     * Unit of measurement (e.g., "°C", "%", "pH", "µS/cm").
     * */
    @Column(length = 50)
    private String unit;

    /**
     * Default constructor required by JPA.
     * */
    public MeasurementType() {}

    /**
     * Creates a new MeasurementType with the specified name and unit.
     *
     * @param name the name of the measurement type
     * @param unit the unit of the measurement type
     */
    public MeasurementType(String name, String unit) {
        assert name != null && unit != null;

        this.name = name;
        this.unit = unit;
    }

    /**
     * Returns the unique identifier of this measurement type.
     * @return the measurement type ID*/
    public Long getId() { return id; }

    /**
     * Sets the unique identifier of this measurement type.
     * @param id the measurement type ID*/
    public void setId(Long id) { this.id = id; }

    /**
     * Returns the descriptive name of this measurement type.
     * @return the name of the measurement type*/
    public String getName() { return name; }

    /**
     * Sets the descriptive name of this measurement type.
     * @param name the name of the measurement type*/
    public void setName(String name) { this.name = name; }

    /**
     * Returns the unit of this measurement type.
     * @return the unit of measurement*/
    public String getUnit() { return unit; }

    /**
     * Sets the unit of this measurement type.
     * @param unit the unit of measurement*/
    public void setUnit(String unit) { this.unit = unit; }

    /**
     * Returns the type of sensor that produces this measurement type.
     * @return the sensor type*/
    public SoilSensorType getSensorType() {
        return sensorType;
    }

    /**
     * Sets the type of sensor that produces this measurement type.
     * @param sensorType the sensor type*/
    public void setSensorType(SoilSensorType sensorType) {
        this.sensorType = sensorType;
    }
}