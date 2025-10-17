package cybertel.fieldproject.backend.services;

import cybertel.fieldproject.backend.DTOs.SensorDTO;
import cybertel.fieldproject.backend.entities.Sensor;
import cybertel.fieldproject.backend.repositories.SensorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

/**
 * Service class responsible for business logic related to Sensor entities.
 * Handles CRUD operations and ensures data consistency
 * before persisting or updating sensors in the database.
 */
@Service
@Transactional
public class SensorService {

    private final SensorRepository sensorRepository;

    public SensorService(SensorRepository sensorRepository) {
        this.sensorRepository = sensorRepository;
    }

    //TODO: Assign API to admin only (for development purposes only)
    /**
     * Retrieves all sensors currently registered in the system.
     * @return List of all Sensor entities
     */
    public List<Sensor> getAllSensors() {
        return sensorRepository.findAll();
    }

    /**
     * Retrieves a sensor by its unique UUID identifier.
     * @param sensorUuid UUID of the sensor to retrieve
     * @return Sensor entity if found
     * @throws ResponseStatusException if no sensor with the given UUID exists
     */
    public Sensor getByUuid(UUID sensorUuid) {
        return sensorRepository.findById(sensorUuid)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Sensor not found: " + sensorUuid));
    }

    /**
     * Creates a new sensor and stores it in the database.
     * Before creating the sensor, checks whether the serial number is already in use.
     * @param dto SensorDTO containing the details of the new sensor
     * @return Created Sensor entity
     * @throws ResponseStatusException if a sensor with the same serial number already exists
     */
    public Sensor create(SensorDTO dto) {
        if (sensorRepository.existsBySerialNumber(dto.serialNumber())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Sensor already exists with serial: " + dto.serialNumber());
        }
        Sensor sensor = new Sensor(
                dto.serialNumber(),
                dto.model(),
                dto.active(),
                dto.latitude(),
                dto.longitude()
        );
        return sensorRepository.save(sensor);
    }

    /**
     Updates an existing sensor identified by its UUID.
     * @param sensorUuid UUID of the sensor to update
     * @param dto SensorDTO containing the updated values
     * @return Updated Sensor entity
     * @throws ResponseStatusException if the sensor is not found
     */
    public Sensor update(UUID sensorUuid, SensorDTO dto) {
        Sensor existing = getByUuid(sensorUuid);
        existing.setModel(dto.model());
        existing.setActive(dto.active());
        existing.setLatitude(dto.latitude());
        existing.setLongitude(dto.longitude());
        return sensorRepository.save(existing);
    }

    /**
     * Deletes a sensor identified by its UUID.
     *
     * @param sensorUuid UUID of the sensor to delete
     * @throws ResponseStatusException if the sensor does not exist
     */
    public void delete(UUID sensorUuid) {
        Sensor existing = getByUuid(sensorUuid);
        sensorRepository.delete(existing);
    }
}