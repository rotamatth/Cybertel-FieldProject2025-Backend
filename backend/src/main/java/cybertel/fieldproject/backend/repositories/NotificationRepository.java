package cybertel.fieldproject.backend.repositories;

import cybertel.fieldproject.backend.entities.Notification;
import cybertel.fieldproject.backend.entities.Sensor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    Optional<Notification> findTop1ByTitleStartingWithAndSensorOrderByTimestampDesc(String label, Sensor sensor);
}
