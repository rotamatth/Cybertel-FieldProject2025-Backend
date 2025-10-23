package cybertel.fieldproject.backend.repositories;

import cybertel.fieldproject.backend.entities.Measure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MeasureRepository extends JpaRepository<Measure, Long> {

    List<Measure> findTop10BySensor_SerialNumberOrderByRecordedAtDesc(String serialNumber);
}