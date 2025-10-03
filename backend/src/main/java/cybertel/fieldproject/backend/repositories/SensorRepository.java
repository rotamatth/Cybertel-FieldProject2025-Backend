package cybertel.fieldproject.backend.repositories;

import cybertel.fieldproject.backend.entities.SensorEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SensorRepository extends JpaRepository<SensorEntity, Long> {

    List<SensorEntity> findByFarmId(Long farmId);

    Optional<SensorEntity> findByIdAndFarmOwnerUsername(Long id, String username);

    List<SensorEntity> findByFarmIdAndFarmOwnerUsername(Long farmId, String username);
}
