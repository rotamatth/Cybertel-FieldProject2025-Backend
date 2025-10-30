package cybertel.fieldproject.backend.mqtt_connection;

import jakarta.annotation.PostConstruct;
import org.eclipse.paho.client.mqttv3.IMqttClient;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Component
public class MqttConnection {

    @Value("${mqtt.broker.ip}")
    private String brokerIp;
    private IMqttClient subscriber;

    public IMqttClient getClient() {
        return subscriber;
    }

    @PostConstruct
    public void connect() {
        MqttConnectOptions options = new MqttConnectOptions();
        options.setAutomaticReconnect(true);
        options.setCleanSession(true);
        options.setConnectionTimeout(10);
        try {
            this.subscriber = new MqttClient("tcp://" + brokerIp + ":1883", UUID.randomUUID().toString());
            this.subscriber.connect(options);
            System.out.println("Connected to MQTT broker at " + brokerIp);
        } catch (MqttException e) {
            System.err.println("Couldn't connect to broker: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
