package cybertel.fieldproject.backend.events;

/**
 * Event used for sending notifications to users when a sensor measurement exceeds a safe threshold.
 * Used for communication between the MQTT bridge, REST controllers, and backend services.
 *
 * @param source        source of the event
 * @param email         email address of the user to be notified
 * @param sensorName    name of the sensor that produced the measurement
 * @param measurementType name of the measurement type (e.g. "temperature", "humidity", "ph")
 **/
public record DangerNotificationEvent(
        Object source,
        String email,
        String sensorName,
        String measurementType
) {}
