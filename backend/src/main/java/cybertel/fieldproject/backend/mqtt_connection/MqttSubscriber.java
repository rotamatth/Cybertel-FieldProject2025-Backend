package cybertel.fieldproject.backend.mqtt_connection;

import cybertel.fieldproject.backend.entities.Measure;
import cybertel.fieldproject.backend.entities.SoilSensorType;
import cybertel.fieldproject.backend.services.MeasureService;
import cybertel.fieldproject.backend.services.NotificationService;
import jakarta.annotation.PostConstruct;
import org.eclipse.paho.client.mqttv3.IMqttClient;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;


/**
 * Subscribes to MQTT topics corresponding to {@link SoilSensorType} values.
 * Handles incoming sensor messages, saves measurements, and triggers notifications.
 */
@Component
public class MqttSubscriber {

    private final MqttConnection mqttConnection;

    private final MeasureService measureService;

    private final NotificationService notificationService;

    public MqttSubscriber(MqttConnection mqttConnection, MeasureService measureService, NotificationService notificationService) {
        this.mqttConnection = mqttConnection;
        this.measureService = measureService;
        this.notificationService = notificationService;
    }


    /**
     * Subscribes to all MQTT topics defined by available {@link SoilSensorType} values.
     * For each incoming message:
     *  - Parses the payload as a {@link BigDecimal} measurement value.
     *  - Saves the measurement using {@link MeasureService}.
     *  - Evaluates and triggers notifications through {@link NotificationService}.
     *
     * Executed automatically after the bean is initialized.
     * Currently assumes a single sensor (serial number "1000").
     */
    @PostConstruct
    public void subscribe() {
        IMqttClient client = mqttConnection.getClient();
        if (client == null || !client.isConnected()) {
            System.err.println("An error occurred while obtaining client connection");
            return;
        }
        for (SoilSensorType sensor : SoilSensorType.values()) {
            try {
                client.subscribe(sensor.getTopic(), (topic, msg) -> {
                    BigDecimal value = new BigDecimal(new String(msg.getPayload()));
                    // TODO: Replace hardcoded serial number once multiple sensors are supported
                    Measure measure = measureService.saveMeasurement("1000", sensor.getLabel(), value);
//                    System.err.printf("Saved measure for %s = %s%n", sensor.getLabel(), value);
                    notificationService.verifyNotificationStatus(measure);
                });
                System.out.println("Subscribed to topic " + sensor.getTopic());
            } catch (Exception e) {
                System.err.println("Couldn't subscribe to topic " + sensor.getTopic() + ": " + Arrays.toString(e.getStackTrace()));
            }
        }
    }
}
