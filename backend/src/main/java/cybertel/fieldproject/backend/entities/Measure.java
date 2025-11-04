package cybertel.fieldproject.backend.entities;

import cybertel.fieldproject.backend.DTOs.MeasureDTO;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a single measurement recorded by a {@link Sensor}.
 * Each Measure links a sensor to a specific {@link MeasurementType},
 * storing the recorded value and timestamp.
 *
 * Example: a temperature reading of 21.5°C for sensor A1 at a specific time.
 */
@Entity
@Table(name = "measures")
public class Measure {

    /**
     * Unique identifier for the measurement record.
     * */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "measure_id")
    private Long id;

    /**
     * The sensor that produced this measurement.
     * */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "serial_number", referencedColumnName = "serial_number", nullable = false)
    private Sensor sensor;

    /**
     * The type of measurement (e.g., temperature, humidity, pH).
     * */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "measurement_type_id", nullable = false)
    private MeasurementType measurementType;

    /**
     * The numeric value recorded for this measurement.
     * */
    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal value;

    /**
     * The timestamp indicating when this measurement was recorded.
     * */
    @Column(name = "recorded_at", nullable = false)
    private LocalDateTime recordedAt;

    /** Default constructor required by JPA. */
    public Measure() {}

    /**
     * Creates a new Measure entity with the given parameters.
     *
     * @param sensor the Sensor that produced this measurement
     * @param measurementType the MeasurementType of this measurement
     * @param value the recorded value
     * @param recordedAt the timestamp when the measurement was taken;
     *
     */
    public Measure(Sensor sensor, MeasurementType measurementType, BigDecimal value, LocalDateTime recordedAt) {
        assert sensor != null && measurementType != null && value != null && recordedAt != null;
        this.sensor = sensor;
        this.measurementType = measurementType;
        this.value = value;
        this.recordedAt = recordedAt;
    }

    /**
     * Creates a new Measure entity with the given parameters.
     *
     * @param sensor the Sensor that produced this measurement
     * @param measurementType the MeasurementType of this measurement
     * @param value the recorded value
     *
     */
    public Measure(Sensor sensor, MeasurementType measurementType, BigDecimal value) {
        assert sensor != null && measurementType != null && value != null;
        this.sensor = sensor;
        this.measurementType = measurementType;
        this.value = value;
        this.recordedAt = LocalDateTime.now();
    }

    /**
     * Converts this entity into a DTO.
     * @param measure the entity to convert
     * @return the DTO representation of this entity
     */
    public static MeasureDTO toMeasureDTO(Measure measure) {
        return new MeasureDTO(
                measure.sensor.getSerialNumber(),
                measure.measurementType.getName(),
                measure.value,
                measure.measurementType.getUnit(),
                measure.recordedAt);
    }

    /**
     * Returns the unique identifier of this measurement.
     * @return the measurement ID*/
    public Long getId() { return id; }

    /**
     * Sets the unique identifier for this measurement.
     * @param id the new measurement ID*/
    public void setId(Long id) { this.id = id; }

    /**
     * Returns the Sensor associated with this measurement.
     * @return the sensor entity*/
    public Sensor getSensor() { return sensor; }

    /**
     * Sets the Sensor associated with this measurement.
     * @param sensor the sensor entity*/
    public void setSensor(Sensor sensor) { this.sensor = sensor; }

    /**
     * Returns the MeasurementType for this measurement.
     * @return the measurement type*/
    public MeasurementType getMeasurementType() { return measurementType; }

    /**
     * Sets the MeasurementType for this measurement.
     * @param measurementType the measurement type*/
    public void setMeasurementType(MeasurementType measurementType) { this.measurementType = measurementType; }

    /**
     * Returns the recorded numeric value.
     * @return the measurement value*/
    public BigDecimal getValue() { return value; }

    /**
     * Sets the recorded numeric value.
     * @param value the measurement value*/
    public void setValue(BigDecimal value) { this.value = value; }

    /**
     * Returns the timestamp when this measurement was recorded.
     * @return the recording timestamp*/
    public LocalDateTime getRecordedAt() { return recordedAt; }

    /**
     * Sets the timestamp for when this measurement was recorded.
     * @param recordedAt the recording timestamp*/
    public void setRecordedAt(LocalDateTime recordedAt) { this.recordedAt = recordedAt; }

    /**
     * Converts the payload of a received message into a string.
     * @param payload the received message payload
     * @return the message payload as a string
     */
    public String readMeasureMessage(byte[] payload) {
        return new String(payload);
    }
}