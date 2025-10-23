package cybertel.fieldproject.backend.entities;

import cybertel.fieldproject.backend.DTOs.FarmSensorDTO;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entity representing the assignment (coupling) between a Farm and a Sensor.
 * Each FarmSensor record represents one sensor physically or logically
 * attached to a specific farm. The relationship is defined as:
 *   - Farm → FarmSensor  : 1 → many
 *   - FarmSensor → Sensor: 1 → 1
 *
 * This ensures a sensor can be assigned to at most one farm at any time.
 */
@Entity
@Table( name = "farm_sensors",
        uniqueConstraints = {@UniqueConstraint(columnNames = { "serial_number" }) // guarantees 1:1 between FarmSensor and Sensor
        }
)
public class FarmSensor {

    /** Internal database identifier (Primary Key). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "farm_sensor_id")
    private Long id;

    /** Globally unique identifier (UUID) for external exposure. */
    @Column(name = "farm_sensor_uuid", nullable = false, unique = true, updatable = false)
    private UUID farmSensorUuid;

    /** Farm to which the sensor is assigned. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "farm_id", nullable = false)
    private Farm farm;

    /**
     * Sensor assigned to this farm.
     * Joined by its primary key (serial_number).
     * The unique constraint ensures that a sensor can appear only once in this table.
     */
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "serial_number", referencedColumnName = "serial_number", nullable = false, unique = true)
    private Sensor sensor;

    /** Timestamp indicating when the sensor was assigned to the farm. */
    @Column(name = "assigned_at", nullable = false)
    private LocalDateTime assignedAt;

    @Column(name = "sensor_name", nullable = false, length = 100)
    private String sensorName;

    /** Constructor required by JPA. */
    public FarmSensor() {}

    /**
     * Constructs a new FarmSensor.
     *
     * @param farm   farm that receives the sensor
     * @param sensor sensor being assigned to the farm
     */
    public FarmSensor(Farm farm, Sensor sensor, String sensorName) {
        this.farm = farm;
        this.sensor = sensor;
        this.sensorName = sensorName;
    }

    /**
     * Automatically sets immutable fields before persisting and saving into the database:
     * - farmSensorUuid (if null)
     * - assignedAt (if null)
     */
    @PrePersist
    public void onCreate() {
        if (this.farmSensorUuid == null) {
            this.farmSensorUuid = UUID.randomUUID();
        }
        if (this.assignedAt == null) {
            this.assignedAt = LocalDateTime.now();
        }
    }
    // -------------------------------------------------------------------------
    // Getters (used for serialization and JPA operations)
    // -------------------------------------------------------------------------

    /**
     * Retrieves the internal database ID of this farm-sensor link.
     * @return internal ID
     */
    public Long getId() {return id;}

    /**
     * Retrieves the globally unique identifier (UUID) for this assignment.
     * @return farm-sensor UUID
     */
    public UUID getFarmSensorUuid() { return farmSensorUuid;}

    /**
     * Retrieves the farm to which the sensor is assigned.
     * @return Farm entity
     */
    public Farm getFarm() { return farm;}

    /**
     * Retrieves the sensor linked to this farm.
     * @return Sensor entity
     */
    public Sensor getSensor() { return sensor;}

    /**
     * Retrieves the timestamp when this assignment was created.
     * @return assignment timestamp
     */
    public LocalDateTime getAssignedAt() { return assignedAt;}

    /**
     * Retrieves the name of the sensor.
     * @return sensor name
     * */
    public String getSensorName() { return sensorName; }

    // -------------------------------------------------------------------------
    // Setters (only for editable or internal-use fields)
    // -------------------------------------------------------------------------
    /**
     * Updates the farm linked to this assignment.
     * Usually managed internally by the application logic.
     * @param farm new Farm entity
     */
    public void setFarm(Farm farm) { this.farm = farm;}

    /**
     * Updates the sensor linked to this assignment.
     * Usually managed internally by the application logic.
     * @param sensor new Sensor entity
     */
    public void setSensor(Sensor sensor) { this.sensor = sensor; }

    /**
     * Manually updates the assignment timestamp.
     * Normally handled automatically when persisting.
     * @param assignedAt timestamp to set
     */
    public void setAssignedAt(LocalDateTime assignedAt) { this.assignedAt = assignedAt; }

    /**
     * Updates the sensor name.
     * @param sensorName the new sensor name
     */
    public void setSensorName(String sensorName) { this.sensorName = sensorName; }

}