package cybertel.fieldproject.backend.entities;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "serial_number", nullable = false)
    private Sensor sensor;

    @Column(name = "notification_did", updatable = false, nullable = false, unique = true)
    private UUID notificationDid;

    @Column(name = "timestamp",  updatable = false, nullable = false)
    private LocalDateTime timestamp;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", updatable = false, nullable = false)
    private NotificationSeverity severity;

    @Column(name = "title",  updatable = false, nullable = false, length = 100)
    private String title;

    @Column(name = "content",  updatable = false, nullable = false, length = 300)
    private String content;

    @Column(name = "is_read", nullable = false)
    private boolean read;

    public Notification() {}

    public Notification(NotificationSeverity severity, String title, String content) {
        this.notificationDid = UUID.randomUUID();
        this.timestamp = LocalDateTime.now();
        this.severity = severity;
        this.title = title;
        this.content = content;
        this.read = false;
    }

    public UUID getNotificationDid() {
        return notificationDid;
    }

    public void setNotificationDid(UUID notificationDid) {
        this.notificationDid = notificationDid;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public NotificationSeverity getSeverity() {
        return severity;
    }

    public void setSeverity(NotificationSeverity severity) {
        this.severity = severity;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }

    public Sensor getSensor() {
        return sensor;
    }

    public void setSensor(Sensor sensor) {
        this.sensor = sensor;
    }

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
