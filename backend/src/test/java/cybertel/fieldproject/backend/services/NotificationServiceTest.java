package cybertel.fieldproject.backend.services;

import cybertel.fieldproject.backend.DTOs.NotificationDTO;
import cybertel.fieldproject.backend.TestFixtures;
import cybertel.fieldproject.backend.entities.*;
import cybertel.fieldproject.backend.events.DangerNotificationEvent;
import cybertel.fieldproject.backend.repositories.FarmSensorRepository;
import cybertel.fieldproject.backend.repositories.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link NotificationService}.
 * Verifies persistence logic, the severity, and security enforcement.
 */
@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
@DisplayName("NotificationService – notification verification and access control")
class NotificationServiceTest {

    @Mock private NotificationRepository notificationRepository;
    @Mock private ApplicationEventPublisher publisher;
    @Mock private FarmSensorRepository farmSensorRepository;

    @InjectMocks
    private NotificationService notificationService;

    private Sensor sensor;
    private MeasurementType measurementType;

    @BeforeEach
    void setUp() {
        sensor = TestFixtures.sampleSensor("SERIAL-001");
        measurementType = new MeasurementType();
        measurementType.setName("Temperature");
        measurementType.setUnit("°C");
        measurementType.setSensorType(SoilSensorType.TEMP);
    }

    // -------------------------------------------------------------------------
    // verifyNotificationStatus
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Does not create new notification when severity remains unchanged")
    void verifyNotificationStatusDoesNotCreateWhenSeverityUnchanged() {
        Measure measure = new Measure(sensor, measurementType, BigDecimal.valueOf(20));
        Notification existing = new Notification(NotificationSeverity.SUCCESS, "TEMP - SUCCESS", "ok");
        existing.setSensor(sensor);

        when(notificationRepository.findTop1ByTitleStartingWithAndSensorOrderByTimestampDesc(measurementType.getName(), sensor))
                .thenReturn(Optional.of(existing));

        notificationService.verifyNotificationStatus(measure);

        verify(notificationRepository, never()).save(any());
        verify(publisher, never()).publishEvent(any());
    }

    @Test
    @DisplayName("Creates and publishes a DANGER notification when severity changes to critical")
    void verifyNotificationStatusCreatesAndPublishesForDangerSeverityChanges() {
        Measure measure = new Measure(sensor, measurementType, BigDecimal.valueOf(SoilSensorType.TEMP.getMax() * 1.3));

        when(notificationRepository.findTop1ByTitleStartingWithAndSensorOrderByTimestampDesc(measurementType.getName(), sensor))
                .thenReturn(Optional.empty());

        User user = new User("kc-id", "username", "user@example.com", "First", "Last");
        Farm farm = new Farm(user, "My farm", null, null);
        FarmSensor farmSensor = new FarmSensor(farm, sensor, "Sensor name");
        when(farmSensorRepository.findBySensor(sensor)).thenReturn(Optional.of(farmSensor));

        notificationService.verifyNotificationStatus(measure);

        ArgumentCaptor<Notification> saved = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(saved.capture());
        Notification notification = saved.getValue();

        assertThat(notification.getSeverity()).isEqualTo(NotificationSeverity.DANGER);
        assertThat(notification.getSensor()).isEqualTo(sensor);

        ArgumentCaptor<DangerNotificationEvent> eventCaptor = ArgumentCaptor.forClass(DangerNotificationEvent.class);
        verify(publisher).publishEvent(eventCaptor.capture());
        DangerNotificationEvent event = eventCaptor.getValue();

        assertThat(event.email()).isEqualTo("user@example.com");
        assertThat(event.sensorName()).isEqualTo("Sensor name");
        assertThat(event.measurementType()).isEqualTo(SoilSensorType.TEMP.getLabel());
    }

    // -------------------------------------------------------------------------
    // markAsRead
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Marks notification as read when user owns it")
    void markAsReadUpdatesNotificationWhenOwnedByUser() {
        UUID notificationDid = UUID.randomUUID();
        Notification notification = new Notification(NotificationSeverity.WARNING, "title", "content");
        notification.setNotificationDid(notificationDid);
        notification.setSensor(sensor);
        notification.setRead(false);

        when(notificationRepository.findAll()).thenReturn(List.of(notification));
        when(farmSensorRepository.existsBySensorAndFarm_User_KeycloakId(sensor, "user-1")).thenReturn(true);

        notificationService.markAsRead(notificationDid, "user-1");

        assertThat(notification.isRead()).isTrue();
        verify(notificationRepository).save(notification);
    }

    @Test
    @DisplayName("Throws AccessDeniedException when user is not owner")
    void markAsReadThrowsAccessDeniedWhenUserDoesNotOwnNotification() {
        UUID notificationDid = UUID.randomUUID();
        Notification notification = new Notification(NotificationSeverity.WARNING, "title", "content");
        notification.setNotificationDid(notificationDid);
        notification.setSensor(sensor);

        when(notificationRepository.findAll()).thenReturn(List.of(notification));
        when(farmSensorRepository.existsBySensorAndFarm_User_KeycloakId(sensor, "user-2")).thenReturn(false);

        assertThatThrownBy(() -> notificationService.markAsRead(notificationDid, "user-2"))
                .isInstanceOf(AccessDeniedException.class);

        verify(notificationRepository, never()).save(any());
    }

    // -------------------------------------------------------------------------
    // getNotificationsForSensor
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Throws AccessDeniedException if user does not own the sensor")
    void getNotificationsForSensorThrowsAccessDeniedWhenSensorNotOwned() {
        UUID sensorUuid = sensor.getSensorUuid();
        when(farmSensorRepository.findBySensor_SensorUuidAndFarm_User_KeycloakId(sensorUuid, "user-3"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> notificationService.getNotificationsForSensor(sensorUuid, "user-3"))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    @DisplayName("Returns NotificationDTO list for owned sensor")
    void getNotificationsForSensorReturnsDtosWhenOwned() {
        UUID sensorUuid = sensor.getSensorUuid();

        FarmSensor farmSensor = new FarmSensor(
                new Farm(new User("kc", "user", "mail@example.com", "F", "L"),
                        "Farm", null, null),
                sensor,
                "SensorName"
        );

        when(farmSensorRepository.findBySensor_SensorUuidAndFarm_User_KeycloakId(sensorUuid, "user-4"))
                .thenReturn(Optional.of(farmSensor));

        Notification notification = new Notification(NotificationSeverity.SUCCESS, "title", "content");
        notification.setNotificationDid(UUID.randomUUID());
        notification.setSensor(sensor);
        notification.setTimestamp(LocalDateTime.now());
        notification.setRead(false);

        NotificationDTO dto = new NotificationDTO(
                notification.getNotificationDid(),
                "SensorName",
                sensor.getSerialNumber(),
                notification.getSeverity(),
                notification.getTitle(),
                notification.getContent(),
                notification.isRead(),
                notification.getTimestamp()
        );

        when(notificationRepository.findAllBySensor(sensorUuid))
                .thenReturn(List.of(dto));

        List<NotificationDTO> Dtos = notificationService.getNotificationsForSensor(sensorUuid, "user-4");

        assertThat(Dtos).hasSize(1);
        NotificationDTO result = Dtos.get(0);

        assertThat(result.sensorSerial()).isEqualTo(sensor.getSerialNumber());
        assertThat(result.sensorName()).isEqualTo("SensorName");
        assertThat(result.title()).isEqualTo("title");
        assertThat(result.content()).isEqualTo("content");
        assertThat(result.severity()).isEqualTo(NotificationSeverity.SUCCESS);
        assertThat(result.read()).isFalse();
    }

    // -------------------------------------------------------------------------
    // getNotificationsForFarm
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Returns NotificationDTO list for a farm the user owns")
    void getNotificationsForFarmReturnsDtosWhenOwned() {
        UUID farmUuid = UUID.randomUUID();

        User user = new User("kc-user", "demo", "demo@example.com", "Demo", "User");
        Farm farm = new Farm(user, "Demo Farm", null, null);

        Sensor sensor = new Sensor("SERIAL-2", "ModelX", true, null, null);
        sensor.onCreate();

        Notification notification = new Notification(NotificationSeverity.SUCCESS, "OK", "All good");
        notification.setNotificationDid(UUID.randomUUID());
        notification.setSensor(sensor);
        notification.setTimestamp(LocalDateTime.now());
        notification.setRead(false);

        NotificationDTO dto = new NotificationDTO(
                notification.getNotificationDid(),
                "SensorName",
                sensor.getSerialNumber(),
                notification.getSeverity(),
                notification.getTitle(),
                notification.getContent(),
                notification.isRead(),
                notification.getTimestamp()
        );

        when(farmSensorRepository.existsByFarm_FarmUuidAndFarm_User_KeycloakId(farmUuid, "kc-user"))
                .thenReturn(true);

        when(notificationRepository.findAllByFarm(farmUuid))
                .thenReturn(List.of(dto));

        List<NotificationDTO> Dtos = notificationService.getNotificationsForFarm(farmUuid, "kc-user");

        assertThat(Dtos).hasSize(1);

        NotificationDTO result = Dtos.get(0);
        assertThat(result.sensorSerial()).isEqualTo("SERIAL-2");
        assertThat(result.title()).isEqualTo("OK");
        assertThat(result.content()).isEqualTo("All good");
        assertThat(result.severity()).isEqualTo(NotificationSeverity.SUCCESS);
        assertThat(result.read()).isFalse();

        verify(notificationRepository).findAllByFarm(farmUuid);
    }
}