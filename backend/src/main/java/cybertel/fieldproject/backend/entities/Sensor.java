package cybertel.fieldproject.backend.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Entity representing a physical IoT sensor.

 * Sensors can be registered independently in the system
 * and later coupled to a Farm through the FarmSensor bridge.
 * The relationship between FarmSensor and Sensor is 1:1.
 */
@Entity
@Table(name = "sensors", uniqueConstraints = { @UniqueConstraint(columnNames = { "serial_number" }) })

public class Sensor {

    /** Unique serial number identifying the sensor (Primary Key). */
    @Id
    @Column(name = "serial_number", length = 100, nullable = false, unique = true)
    @NotBlank
    @Size(max = 100)
    private String serialNumber;

    /** Globally unique identifier (UUID) for external exposure; immutable once set. */
    @Column(name = "sensor_uuid", nullable = false, unique = true, updatable = false)
    private UUID sensorUuid;

    /** Model or type of the sensor hardware. */
    @Column(name = "model", length = 100, nullable = false)
    @NotBlank
    @Size(max = 100)
    private String model;

    /** Indicates whether the sensor is active and transmitting data. */
    @Column(name = "active", nullable = false)
    private boolean active = true;

    /** Latitude coordinate of the sensor’s physical location (if applicable). */
    @Column(name = "latitude", precision = 10, scale = 7)
    private BigDecimal latitude;

    /** Longitude coordinate of the sensor’s physical location (if applicable). */
    @Column(name = "longitude", precision = 10, scale = 7)
    private BigDecimal longitude;

    /** Timestamp indicating when the sensor record was created. */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "sensor", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private final List<Notification> notifications = new ArrayList<>();

    /** Default constructor required by JPA. */
    public Sensor() {} // JPA

    /**
     * Constructs a new Sensor instance.

     * @param serialNumber unique serial number identifying the sensor
     * @param model model or type of the sensor hardware
     * @param active indicates whether the sensor is active
     * @param latitude optional latitude coordinate
     * @param longitude optional longitude coordinate
     */
    public Sensor(String serialNumber, String model, boolean active, BigDecimal latitude, BigDecimal longitude) {
        this.serialNumber = serialNumber;
        this.model = model;
        this.active = active;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    /**
     * Automatically sets the creation timestamp before persisting the entity.
     * Called once when the entity is first saved.
     */
    @PrePersist
    public void onCreate() {
        if (this.createdAt == null) {this.createdAt = LocalDateTime.now();}
        if(this.sensorUuid == null) {this.sensorUuid = UUID.randomUUID();}
    }

// -------------------------------------------------------------------------
// Getters (used for serialization and JPA operations)
// -------------------------------------------------------------------------
    /**
     * Retrieves the unique serial number of the sensor.
     * @return sensor serial number
     */
    public String getSerialNumber() {
        return serialNumber;
    }

    /**
     * Retrieves the immutable UUID used for external references.
     * @return sensor UUID
     */
    public UUID getSensorUuid() { return sensorUuid;}

    /**
     * Retrieves the model or type of the sensor hardware.
     * @return sensor model
     */
    public String getModel() {return model;}

    /**
     * Indicates whether the sensor is active.
     * @return true if active, false otherwise
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Retrieves the latitude coordinate of the sensor location.
     * @return latitude as BigDecimal
     */
    public BigDecimal getLatitude() {
        return latitude;
    }

    /**
     * Retrieves the longitude coordinate of the sensor location.
     * @return longitude as BigDecimal
     */
    public BigDecimal getLongitude() {
        return longitude;
    }

    /**
     * Retrieves the timestamp of when the sensor record was created.
     * @return creation timestamp
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

// -------------------------------------------------------------------------
// Setters (only for editable fields)
// -------------------------------------------------------------------------
    /**
     * Updates the model or type of the sensor hardware.
     * @param model new model name
     */
    public void setModel(String model) {
        this.model = model;
    }

    /**
     * Sets the active status of the sensor.
     * @param active true to activate, false to deactivate
     */
    public void setActive(boolean active) {
        this.active = active;
    }

    /**
     * Updates the latitude coordinate of the sensor.
     * @param latitude new latitude coordinate
     */
    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }

    /**
     * Updates the longitude coordinate of the sensor.
     * @param longitude new longitude coordinate
     */
    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }

    /**
     * Manually updates the creation timestamp.
     * Normally handled automatically during persistence.
     * @param createdAt timestamp value to set
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

}