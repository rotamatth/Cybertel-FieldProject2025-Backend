package cybertel.fieldproject.backend.repositories;

import cybertel.fieldproject.backend.entities.MeasurementType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface MeasurementTypeRepository extends JpaRepository<MeasurementType, Long> {
    Optional<MeasurementType> findByNameIgnoreCase(String name);
}