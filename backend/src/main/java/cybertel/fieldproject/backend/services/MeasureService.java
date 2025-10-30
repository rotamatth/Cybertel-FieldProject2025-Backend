package cybertel.fieldproject.backend.services;

import cybertel.fieldproject.backend.DTOs.MeasureDTO;
import cybertel.fieldproject.backend.entities.Measure;
import cybertel.fieldproject.backend.entities.MeasurementType;
import cybertel.fieldproject.backend.entities.Sensor;
import cybertel.fieldproject.backend.repositories.MeasureRepository;
import cybertel.fieldproject.backend.repositories.MeasurementTypeRepository;
import cybertel.fieldproject.backend.repositories.SensorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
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

//    /**
//     * Saves a new measurement entry for a given sensor and measurement type.
//
//     * The method validates that the sensor belongs to the authenticated user
//     * (via Keycloak ID) before persisting the measurement. If the provided
//     * timestamp is {@code null}, the current time is automatically used.
//     *
//     * @param dto immutable {@link MeasureDTO} containing the measurement data
//     * @param keycloakUserId  Keycloak user ID used to validate sensor ownership
//     * @return the saved {@link Measure} entity
//     * @throws IllegalArgumentException if the sensor or measurement type cannot be found
//     */
//    @Transactional
//    public Measure saveMeasurement(MeasureDTO dto, String keycloakUserId) {
//        Sensor sensor = sensorRepository.findBySensorUuidAndUserId(UUID.fromString(dto.serialNumber()), keycloakUserId)
//                .orElseThrow(() -> new IllegalArgumentException("Sensor not found: " + dto.serialNumber()));
//
//        MeasurementType type = measurementTypeRepository.findByNameIgnoreCase(dto.measurementType())
//                .orElseThrow(() -> new IllegalArgumentException("Measurement type not found: " + dto.measurementType()));
//
//        Measure measure = new Measure();
//        measure.setSensor(sensor);
//        measure.setMeasurementType(type);
//        measure.setValue(dto.value());
//        measure.setRecordedAt(dto.recordedAt() != null ? dto.recordedAt() : LocalDateTime.now());
//
//        return measureRepository.save(measure);
//    }

    @Transactional
    public void saveMeasurement(MeasureDTO dto) {
        Sensor sensor = sensorRepository.findBySerialNumber(dto.serialNumber())
                .orElseThrow(() -> new IllegalArgumentException("Sensor not found: " + dto.serialNumber()));

        MeasurementType type = measurementTypeRepository.findByNameIgnoreCase(dto.measurementType())
                .orElseThrow(() -> new IllegalArgumentException("Measurement type not found: " + dto.measurementType()));

        Measure measure = new Measure();
        measure.setSensor(sensor);
        measure.setMeasurementType(type);
        measure.setValue(dto.value());
        measure.setRecordedAt(dto.recordedAt() != null ? dto.recordedAt() : LocalDateTime.now());

        measureRepository.save(measure);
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
     * Retrieves the 10 most recent measurements recorded by a specific sensor.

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