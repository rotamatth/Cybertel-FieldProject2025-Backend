package cybertel.fieldproject.backend.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "farms",
        uniqueConstraints = { @UniqueConstraint(columnNames = {"user_id", "name"}) }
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
     * <p>
     * Uses {@link FetchType#LAZY} to avoid unnecessary loading of the {@link User} entity
     * unless explicitly accessed.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false) //FetchType.LAZY, meaning that the User entity will only be loaded from the database when explicitly accessed
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /** Name of the farm. Must be unique per user. */
    @Column(name = "farm_name", nullable = false, length = 150)
    private String farmName;

    @Column(name = "latitude", nullable = false, precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(name = "longitude", nullable = false, precision = 10, scale = 7)
    private BigDecimal longitude;

    /**
     * Timestamp indicating when the farm was created.
     * <p>
     * Automatically set by the database on insertion. Not updatable.
     */
    @Column(name = "created_at", updatable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime createdAt;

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
