package cybertel.fieldproject.backend.mqtt_connection;

import org.eclipse.paho.client.mqttv3.IMqttClient;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;

class MqttConnectionTest {

    private MqttConnection mqttConnection;

    @BeforeEach
    void setup() {
        mqttConnection = new MqttConnection();
        ReflectionTestUtils.setField(mqttConnection, "brokerIp", "127.0.0.1");
    }

    @Test
    @DisplayName("connect() successfully creates and connects the MQTT client")
    void testConnectSuccess() throws Exception {
        try (MockedConstruction<MqttClient> ignored = Mockito.mockConstruction(
                MqttClient.class,
                (client, context) -> Mockito.doNothing().when(client).connect(any(MqttConnectOptions.class))
        )) {

            mqttConnection.connect();

            IMqttClient result = mqttConnection.getClient();
            assertThat(result).isNotNull();
            Mockito.verify(result).connect(any(MqttConnectOptions.class));
        }
    }

    @Test
    @DisplayName("connect() handles MqttException gracefully")
    void testConnectFailure() throws Exception {
        try (MockedConstruction<MqttClient> ignored = Mockito.mockConstruction(
                MqttClient.class,
                (client, context) -> Mockito.doThrow(new MqttException(99))
                        .when(client).connect(any(MqttConnectOptions.class))
        )) {

            mqttConnection.connect();

            IMqttClient result = mqttConnection.getClient();
            assertThat(result).isNotNull(); // instance created
            // but the connection failed → not connected
            Mockito.verify(result).connect(any(MqttConnectOptions.class));
        }
    }
}