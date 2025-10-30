package cybertel.fieldproject.backend.repositories;

import cybertel.fieldproject.backend.entities.Measure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Repository interface for accessing and managing {@link Measure} entities.

 * Extends {@link JpaRepository} to provide standard CRUD operations and
 * defines custom queries for retrieving sensor measurement data.
 */
@Repository
public interface MeasureRepository extends JpaRepository<Measure, Long> {

    /**
     * Retrieves the 10 most recent measurements recorded by a specific sensor,
     * ordered by timestamp in descending order.
     *
     * @param serialNumber the unique serial number of the sensor
     * @return a list containing up to 10 of the latest {@link Measure} entities
     */
    List<Measure> findTop10BySensor_SerialNumberOrderByRecordedAtDesc(String serialNumber);

    /**
     * Retrieves all measurements recorded by a specific sensor,
     * ordered by timestamp in descending order.
     *
     * @param serialNumber the unique serial number of the sensor
     * @return a list containing up to 10 of the latest {@link Measure} entities
     */
    List<Measure> findAllBySensor_SerialNumberOrderByRecordedAtDesc(String serialNumber);
}