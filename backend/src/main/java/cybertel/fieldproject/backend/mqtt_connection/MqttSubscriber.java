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
