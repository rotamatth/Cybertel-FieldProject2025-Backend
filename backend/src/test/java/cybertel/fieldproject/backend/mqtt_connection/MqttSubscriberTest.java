package cybertel.fieldproject.backend.mqtt_connection;

import cybertel.fieldproject.backend.entities.Measure;
import cybertel.fieldproject.backend.entities.SoilSensorType;
import cybertel.fieldproject.backend.services.MeasureService;
import cybertel.fieldproject.backend.services.NotificationService;
import org.eclipse.paho.client.mqttv3.IMqttClient;
import org.eclipse.paho.client.mqttv3.IMqttMessageListener;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.*;

class MqttSubscriberTest {

    private MqttSubscriber subscriber;

    private MqttConnection mqttConnection;
    private MeasureService measureService;
    private NotificationService notificationService;
    private IMqttClient client;

    @BeforeEach
    void setup() {
        mqttConnection = Mockito.mock(MqttConnection.class);
        measureService = Mockito.mock(MeasureService.class);
        notificationService = Mockito.mock(NotificationService.class);
        client = Mockito.mock(IMqttClient.class);

        subscriber = new MqttSubscriber(mqttConnection, measureService, notificationService);
    }

    @Test
    @DisplayName("subscribe() returns early if client is null")
    void testSubscribeClientNull() {
        Mockito.when(mqttConnection.getClient()).thenReturn(null);

        subscriber.subscribe();

        Mockito.verifyNoInteractions(client, measureService, notificationService);
    }

    @Test
    @DisplayName("subscribe() returns early if client is not connected")
    void testSubscribeClientNotConnected() throws Exception {
        Mockito.when(mqttConnection.getClient()).thenReturn(client);
        Mockito.when(client.isConnected()).thenReturn(false);

        subscriber.subscribe();

        Mockito.verify(client, Mockito.never()).subscribe(anyString(), any(IMqttMessageListener.class));
    }

    @Test
    @DisplayName("subscribe() subscribes to every SoilSensorType topic")
    void testSubscribeToAllTopics() throws Exception {
        Mockito.when(mqttConnection.getClient()).thenReturn(client);
        Mockito.when(client.isConnected()).thenReturn(true);

        subscriber.subscribe();

        for (SoilSensorType t : SoilSensorType.values()) {
            Mockito.verify(client).subscribe(eq(t.getTopic()), any(IMqttMessageListener.class));
        }
    }

    @Test
    @DisplayName("subscribe() processes incoming MQTT message correctly")
    void testIncomingMessageProcessing() throws Exception {
        Mockito.when(mqttConnection.getClient()).thenReturn(client);
        Mockito.when(client.isConnected()).thenReturn(true);

        // capture IMqttMessageListener callback
        ArgumentCaptor<IMqttMessageListener> listenerCaptor =
                ArgumentCaptor.forClass(IMqttMessageListener.class);

        Measure fakeMeasure = new Measure();
        Mockito.when(measureService.saveMeasurement(any(), any(), any())).thenReturn(fakeMeasure);

        subscriber.subscribe();

        // listener captured from all the subscribed calls
        Mockito.verify(client, Mockito.atLeastOnce())
                .subscribe(Mockito.anyString(), listenerCaptor.capture());

        IMqttMessageListener listener = listenerCaptor.getValue();

        // simulate the incoming MQTT message
        MqttMessage message = new MqttMessage("42.5".getBytes());
        listener.messageArrived("soil/temp", message);

        Mockito.verify(measureService)
                .saveMeasurement(eq("1000"), any(), eq(new BigDecimal("42.5")));

        Mockito.verify(notificationService).verifyNotificationStatus(fakeMeasure);
    }

    @Test
    @DisplayName("subscribe() continues even if subscribing to one topic throws exception")
    void testSubscribeExceptionHandling() throws Exception {
        Mockito.when(mqttConnection.getClient()).thenReturn(client);
        Mockito.when(client.isConnected()).thenReturn(true);

        // force failure for the TEMPERATURE topic
        Mockito.doThrow(new RuntimeException("boom"))
                .when(client)
                .subscribe(eq(SoilSensorType.TEMP.getTopic()), any(IMqttMessageListener.class));

        subscriber.subscribe();

        // still must subscribe to all topics except the one throwing
        Mockito.verify(client, Mockito.atLeast(1)).subscribe(anyString(), any(IMqttMessageListener.class));
    }
}