package cybertel.fieldproject.backend.services;

import cybertel.fieldproject.backend.DTOs.MeasureDTO;
import cybertel.fieldproject.backend.entities.Measure;
import cybertel.fieldproject.backend.entities.MeasurementType;
import cybertel.fieldproject.backend.entities.Sensor;
import cybertel.fieldproject.backend.repositories.FarmSensorRepository;
import cybertel.fieldproject.backend.repositories.MeasureRepository;
import cybertel.fieldproject.backend.repositories.MeasurementTypeRepository;
import cybertel.fieldproject.backend.repositories.SensorRepository;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service class for handling business logic related to {@link Measure} entities.

 * Provides methods for saving new sensor measurements and retrieving the latest
 * readings for a specific sensor. Ensures user ownership validation through Keycloak IDs.
 */
@Service
public class MeasureService {

    private final MeasureRepository measureRepository;
    private final SensorRepository sensorRepository;
    private final MeasurementTypeRepository measurementTypeRepository;

    /**
     * Constructs a new {@code MeasureService} with the required repository dependencies.
     *
     * @param measureRepository repository for persisting and retrieving {@link Measure} entities
     * @param sensorRepository repository for validating and fetching {@link Sensor} entities
     * @param measurementTypeRepository repository for accessing {@link MeasurementType} definitions
     */
    public MeasureService(
            MeasureRepository measureRepository,
            SensorRepository sensorRepository,
            MeasurementTypeRepository measurementTypeRepository
    ) {
        this.measureRepository = measureRepository;
        this.sensorRepository = sensorRepository;
        this.measurementTypeRepository = measurementTypeRepository;
    }


    /**
     * Saves a new measurement entry for a given sensor and measurement type.
     *
     * This method is used for direct data ingestion from sensors through MQTT.
     * It intentionally does not validate user or farm ownership because sensors may start transmitting data immediately
     * after installation, before being paired with a farm. Once pairing occurs, all existing measurements remain
     * valid and automatically linked through the sensor reference.
     *
     * The method focuses solely on persisting valid sensor data without ownership
     * dependencies, ensuring no measurements are lost during the initial setup phase.
     *
     * @param serialNumber    the serial number of the sensor
     * @param measurementType the name of the measurement type (for example, "temperature" or "humidity")
     * @param value           the numeric value recorded by the sensor
     * @return the saved {@link Measure} entity
     * @throws IllegalArgumentException if the sensor or measurement type cannot be found
     */
    @Transactional
    public Measure saveMeasurement(String serialNumber, String measurementType, BigDecimal value) {
        Sensor sensor = sensorRepository.findBySerialNumber(serialNumber)
                .orElseThrow(() -> new IllegalArgumentException("Sensor not found: " + serialNumber));

        MeasurementType type = measurementTypeRepository.findByNameIgnoreCase(measurementType)
                .orElseThrow(() -> new IllegalArgumentException("Measurement type not found: " + measurementType));

        Measure measure = new Measure(
                sensor,
                type,
                value
        );

        measureRepository.save(measure);
        return measure;
    }

    /**
     * Retrieves the 10 most recent measurements recorded by a specific sensor.
     * The method ensures that the sensor belongs to the requesting user
     * (based on Keycloak user ID) before returning any results.
     *
     * @param serialNumber    the UUID of the sensor (as a string)
     * @param keycloakUserId  the Keycloak user ID used for access validation
     * @return a list of up to 10 recent {@link Measure} entities, sorted by timestamp descending
     * @throws IllegalArgumentException if the sensor cannot be found or is not owned by the user
     */
    public List<MeasureDTO> getLatestMeasurements(String serialNumber, String keycloakUserId) {

        sensorRepository.findBySensorUuidAndUserId(UUID.fromString(serialNumber), keycloakUserId)
                .orElseThrow(() -> new IllegalArgumentException("Sensor not found: " + serialNumber));

        return measureRepository
                .findTop10BySensor_SerialNumberOrderByRecordedAtDesc(serialNumber)
                .stream()
                .map(Measure::toMeasureDTO)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves all measurements recorded by a specific sensor.
     * The method ensures that the sensor belongs to the requesting user
     * (based on Keycloak user ID) before returning any results.
     *
     * @param serialNumber    the UUID of the sensor (as a string)
     * @param keycloakUserId  the Keycloak user ID used for access validation
     * @return a list of up to 10 recent {@link Measure} entities, sorted by timestamp descending
     * @throws IllegalArgumentException if the sensor cannot be found or is not owned by the user
     */
    public List<MeasureDTO> getAllMeasurements(String serialNumber, String keycloakUserId) {

        sensorRepository.findBySensorUuidAndUserId(UUID.fromString(serialNumber), keycloakUserId)
                .orElseThrow(() -> new IllegalArgumentException("Sensor not found: " + serialNumber));

        return measureRepository
                .findAllBySensor_SerialNumberOrderByRecordedAtDesc(serialNumber)
                .stream()
                .map(Measure::toMeasureDTO)
                .collect(Collectors.toList());
    }
}