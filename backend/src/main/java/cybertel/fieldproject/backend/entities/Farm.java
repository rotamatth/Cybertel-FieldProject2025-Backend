package cybertel.fieldproject.backend.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(
        name = "farms",
        uniqueConstraints = { @UniqueConstraint(columnNames = {"user_id", "farm_name"}) }
)

public class Farm {
    /** Auto-generated primary key (internal database ID). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Globally unique identifier (UUID) for the farm, immutable once created. */
    @Column(name = "farm_uuid", updatable = false, nullable = false, unique = true)
    private UUID farmUuid;

    /**
     * The user who owns this farm.
     * Uses {@link FetchType#LAZY} to avoid unnecessary loading of the {@link User} entity
     * unless explicitly accessed.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /** Name of the farm. Must be unique per user. */
    @Column(name = "farm_name", nullable = false, length = 150)
    private String farmName;

    /** Latitude coordinate of the farm.*/
    @Column(name = "latitude", precision = 10, scale = 7)
    private BigDecimal latitude;

    /** Longitude coordinate of the farm. */
    @Column(name = "longitude", precision = 10, scale = 7)
    private BigDecimal longitude;

    /**
     * Timestamp indicating when the farm was created.
     * Automatically set by the database on insertion. Not updatable.
     */
    @Column(name = "created_at", updatable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime createdAt;

    /**
     * List of sensor assignments
     * It allows you to fetch all sensors for a given farm directly through the entity graph if needed.
     * It also ensures the farm–sensor link remains consistent in memory (bidirectional sync)
     * when the farm is updated.
     * */
    @OneToMany(mappedBy = "farm", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private final List<FarmSensor> farmSensors = new ArrayList<>();

    /**
     * Adds a sensor assignment to this farm.*/
    public void addFarmSensor(FarmSensor farmSensor) {
        farmSensors.add(farmSensor);
        farmSensor.setFarm(this);
    }
    /**
     * Removes a sensor assignment from this farm.*/
    public void removeFarmSensor(FarmSensor farmSensor) {
        farmSensors.remove(farmSensor);
        farmSensor.setFarm(null);
    }
    /**
     * Protected no-args constructor required by JPA.
     * Should not be used directly in application code.
     */
    protected Farm() {}  // JPA only

    /**
     * Creates a new {@link Farm} instance associated with the specified user.
     * A random UUID is automatically assigned at creation.
     *
     * @param user      the {@link User} who owns the farm
     * @param farmName      the name of the farm (must be unique for this user)
     * @param latitude  the latitude coordinate of the farm
     * @param longitude the longitude coordinate of the farm
     */
    public Farm(User user, String farmName, BigDecimal latitude, BigDecimal longitude) {
        this.user = user;
        this.farmName = farmName;
        this.latitude = latitude;
        this.longitude = longitude;
        this.farmUuid = UUID.randomUUID();
    }

    /**
     * Ensures UUID and creation timestamp are populated before insertion.
     * This method runs automatically when the entity is persisted.
     */
    @PrePersist
    protected void onCreate() {
        if (this.farmUuid == null) {
            this.farmUuid = UUID.randomUUID();
        }
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    /**
     * Recomputes the farm’s latitude and longitude as the average of all
     * assigned sensors coordinates.

     * - If no sensors are assigned, the farm’s coordinates remain unchanged.
     * - If exactly one sensor is assigned, the farm takes its coordinates.
     * - If multiple sensors exist, the centroid (average lat/lon) is used.
     */
    public void recomputeCoordinatesFromSensors() {
        if (farmSensors.isEmpty()) {
            return;
        }
        BigDecimal sumLat = BigDecimal.ZERO;
        BigDecimal sumLon = BigDecimal.ZERO;

        int count = 0;

        for (FarmSensor fs : farmSensors) {
            Sensor sensor = fs.getSensor();

            if (sensor == null || sensor.getLatitude() == null || sensor.getLongitude() == null) {
                continue; //skip invalid sensor
            }
            sumLat = sumLat.add(sensor.getLatitude());
            sumLon = sumLon.add(sensor.getLongitude());
            count++;
        }
        if (count == 0) return;

        this.latitude = sumLat.divide(BigDecimal.valueOf(count), 7, RoundingMode.HALF_UP);
        this.longitude = sumLon.divide(BigDecimal.valueOf(count), 7, RoundingMode.HALF_UP);
    }


    // -------------------------------------------------------------------------
    // Getters (used for serialization and JPA operations)
    // -------------------------------------------------------------------------

    /** @return the internal database ID of the farm */
    public Long getId() { return id; }

    /** @return the {@link User} who owns this farm */
    public User getUser() { return user; }

    /** @return the name of the farm */
    public String getFarmName() { return farmName; }

    /** @return the latitude coordinate of the farm */
    public BigDecimal getLatitude() { return latitude; }

    /** @return the longitude coordinate of the farm */
    public BigDecimal getLongitude() { return longitude; }

    /** @return the timestamp when the farm was created */
    public LocalDateTime getCreatedAt() { return createdAt; }

    /** @return the globally unique UUID of the farm */
    public UUID getFarmUuid() { return farmUuid; }



    // -------------------------------------------------------------------------
    // Setters (only for editable fields)
    // -------------------------------------------------------------------------

    /**
     * Updates the farm’s name.
     * @param name the new name for the farm
     */
    public void setFarmName(String name) { this.farmName = name; }

    /**
     * Updates the farm’s latitude coordinate.
     * @param latitude the new latitude value
     */
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }

    /**
     * Updates the farm’s longitude coordinate.
     * @param longitude the new longitude value
     */
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }

    /**
     * Sets the farm’s UUID.
     * Should normally only be called internally (e.g., by JPA or when restoring from persistence).
     * @param farmUuid the UUID to assign to this farm
     */
    public void setFarmUuid(UUID farmUuid) { this.farmUuid = farmUuid; }
    }
