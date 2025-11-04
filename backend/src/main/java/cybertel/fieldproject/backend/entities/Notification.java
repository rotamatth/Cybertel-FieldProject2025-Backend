package cybertel.fieldproject.backend.entities;

import cybertel.fieldproject.backend.DTOs.NotificationDTO;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "notifications")
public class Notification {

    /**
     * Auto-generated primary key (internal database ID).
     * */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /**
     * Sensor serialNumber which this notification is associated.
     * */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "serial_number", nullable = false)
    private Sensor sensor;

    /**
     * Global unique identifier (UUID) for this notification.
     * */
    @Column(name = "notification_did", updatable = false, nullable = false, unique = true)
    private UUID notificationDid;

    /**
     * Timestamp indicating when this notification was created.
     * */
    @Column(name = "timestamp",  updatable = false, nullable = false)
    private LocalDateTime timestamp;

    /**
     * Severity of the notification.
     * */
    @Enumerated(EnumType.STRING)
    @Column(name = "severity", updatable = false, nullable = false)
    private NotificationSeverity severity;

    /**
     * Title of the notification.
     * */
    @Column(name = "title",  updatable = false, nullable = false, length = 100)
    private String title;

    /**
     * Content of the notification.
     * */
    @Column(name = "content",  updatable = false, nullable = false, length = 300)
    private String content;

    /**
     * Indicates whether the notification read by the user.
     * */
    @Column(name = "is_read", nullable = false)
    private boolean read;

    public Notification() {}

    /**
     * Constructs a new Notification.
     * @param severity severity of the notification
     * @param title title of the notification
     * @param content content of the notification
     * */
    public Notification(NotificationSeverity severity, String title, String content) {
        this.notificationDid = UUID.randomUUID();
        this.timestamp = LocalDateTime.now();
        this.severity = severity;
        this.title = title;
        this.content = content;
        this.read = false;
    }


    /**
     * Converts this entity into a DTO.
     * @param notification the entity to convert
     * @return the DTO representation of this entity
     * */
    public static NotificationDTO toNotificationDTO(Notification notification) {
        if (notification == null) return null;

        return new NotificationDTO(
                notification.getNotificationDid(),
                notification.getSensor() != null ? notification.getSensor().getSensorUuid() : null,
                notification.getSensor() != null ? notification.getSensor().getSerialNumber() : null,
                notification.getSeverity(),
                notification.getTitle(),
                notification.getContent(),
                notification.isRead(),
                notification.getTimestamp()
        );
    }


    /**
     * Retrieves the global unique identifier (UUID) for this notification.
     * @return notification UUID
     * */
    public UUID getNotificationDid() {
        return notificationDid;
    }
    /**
     * Sets the global unique identifier (UUID) for this notification.
     * @param notificationDid the new notification UUID
     * */
    public void setNotificationDid(UUID notificationDid) {
        this.notificationDid = notificationDid;
    }

    /**
     * Retrieves the timestamp indicating when this notification was created.
     * @return the notification timestamp
     * */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /**
     * Sets the timestamp indicating when this notification was created.
     * @param timestamp the new notification timestamp
     * */
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Retrieves the severity of this notification.
     * @return the notification severity
     * */
    public NotificationSeverity getSeverity() {
        return severity;
    }

    /**
     * Sets the severity of this notification.
     * @param severity the new notification severity
     * */
    public void setSeverity(NotificationSeverity severity) {
        this.severity = severity;
    }

    /**
     * Retrieves the title of this notification.
     * @return the notification title
     * */
    public String getTitle() {
        return title;
    }

    /**
     * Sets the title of this notification.
     * @param title the new notification title
     * */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Retrieves the content of this notification.
     * @return the notification content
     * */
    public String getContent() {
        return content;
    }

    /**
     * Sets the content of this notification.
     * @param content the new notification content
     * */
    public void setContent(String content) {
        this.content = content;
    }

    /**
     * Retrieves the internal database ID of this notification.
     * @return the notification ID
     * */
    public Long getId() {
        return id;
    }

    /**
     * Sets the internal database ID of this notification.
     * @param id the new notification ID
     * */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Indicates whether the user has read this notification.
     * @return true if read, false otherwise
     * */
    public boolean isRead() {
        return read;
    }

    /**
     * Sets whether the user has read the notification.
     * @param read true if read, false otherwise
     * */
    public void setRead(boolean read) {
        this.read = read;
    }

    /**
     * Retrieves the of sensor which this notification is associated.
     * @return the sensor
     * */
    public Sensor getSensor() {
        return sensor;
    }

    /**
     * Sets the sensor with whom the notification is associated.
     * @param sensor the new sensor
     * */
    public void setSensor(Sensor sensor) {
        this.sensor = sensor;
    }

    /**
     * Evaluates a measurement value against the expected range of the given {@link SoilSensorType}
     * and determines the corresponding {@link NotificationSeverity}.
     *
     * The severity is assigned as:
     *  - SUCCESS if within range
     *  - WARNING if slightly outside limits
     *  - DANGER if critically out of range (below min*0.8 or above max*1.2)
     *
     * Creates a new {@link Notification} with an appropriate title and message.
     *
     * @param type  sensor type defining the normal value range
     * @param value measured value to evaluate
     * @return a new {@link Notification} describing the result
     */
    public static Notification evaluate(SoilSensorType type, double value) {
        NotificationSeverity severity = NotificationSeverity.SUCCESS;
        String content = String.format("Misurazione di %s regolare (%.2f).", type.getLabel(), value);
        if (value < type.getMin() * 0.8 || value > type.getMax() * 1.2) {
            severity = NotificationSeverity.DANGER;
            content = String.format("Allarme: %s in condizioni critiche (%.2f)!", type.getLabel(), value);
        } else if (value < type.getMin() || value > type.getMax()) {
            severity = NotificationSeverity.WARNING;
            content = String.format("Attenzione: %s fuori dai limiti ottimali (%.2f).", type.getLabel(), value);
        }
        return new Notification(severity, type.getLabel() + " - " + severity.name(), content);
    }
}
