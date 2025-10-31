package cybertel.fieldproject.backend.events;

public record DangerNotificationEvent(
        Object source,
        String email,
        String sensorName,
        String measurementType
) {}
