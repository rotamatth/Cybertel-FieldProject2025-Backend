package cybertel.fieldproject.backend.services;

import cybertel.fieldproject.backend.entities.Measure;
import cybertel.fieldproject.backend.entities.Notification;
import cybertel.fieldproject.backend.entities.SoilSensorType;
import cybertel.fieldproject.backend.repositories.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class NotificationService {
    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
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
        } catch (Exception e) {
            System.err.println("❌ Notification creation failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
