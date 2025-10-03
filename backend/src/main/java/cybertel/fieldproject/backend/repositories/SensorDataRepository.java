package cybertel.fieldproject.backend.repositories;

import cybertel.fieldproject.backend.entities.SensorDataEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SensorDataRepository extends JpaRepository<SensorDataEntity, Long> {

    List<SensorDataEntity> findBySensorIdOrderByTimestampDesc(Long sensorId);
}
