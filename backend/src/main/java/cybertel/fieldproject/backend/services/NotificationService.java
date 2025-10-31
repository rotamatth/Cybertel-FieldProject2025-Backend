package cybertel.fieldproject.backend.services;

import cybertel.fieldproject.backend.entities.*;
import cybertel.fieldproject.backend.events.DangerNotificationEvent;
import cybertel.fieldproject.backend.repositories.FarmSensorRepository;
import cybertel.fieldproject.backend.repositories.NotificationRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final ApplicationEventPublisher publisher;
    private final FarmSensorRepository farmSensorRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            ApplicationEventPublisher publisher,
            FarmSensorRepository farmSensorRepository
    ) {
        this.notificationRepository = notificationRepository;
        this.publisher = publisher;
        this.farmSensorRepository = farmSensorRepository;
    }

    public void verifyNotificationStatus(Measure measure) {
        try {
            SoilSensorType sensorType = measure.getMeasurementType().getSensorType();
            double value = measure.getValue().doubleValue();
            Optional<Notification> last = notificationRepository
                    .findTop1ByTitleStartingWithAndSensorOrderByTimestampDesc(
                            measure.getMeasurementType().getName(),
                            measure.getSensor()
                    );
            Notification notification = Notification.evaluate(sensorType, value);
            boolean shouldCreate = last.map(n -> n.getSeverity() != notification.getSeverity()).orElse(true);
            if (!shouldCreate) return;
            notification.setSensor(measure.getSensor());
            notificationRepository.save(notification);
            sendEmailNotification(notification, sensorType);
        } catch (Exception e) {
            System.err.println("Notification creation failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void sendEmailNotification(Notification notification, SoilSensorType sensorType) {
        FarmSensor fs = farmSensorRepository
                .findBySensor(notification.getSensor())
                .orElseThrow(() -> new RuntimeException("Farm sensor not found"));

        String userEmail = fs.getFarm().getUser().getEmail();

        if(notification.getSeverity() == NotificationSeverity.DANGER) {
            publisher.publishEvent(
                    new DangerNotificationEvent(
                            this,
                            userEmail,
                            fs.getSensorName(),
                            sensorType.getLabel()
                    )
            );
        }
    }
}
