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
import java.util.stream.Collectors;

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
     * @return List of all Sensor DTOs
     */
    public List<SensorDTO> getAllSensors() {
        return sensorRepository.findAll()
                .stream()
                .map(SensorDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a sensor by its unique UUID identifier.
     * @param sensorUuid UUID of the sensor to retrieve
     * @return SensorDTO if found
     * @throws ResponseStatusException if no sensor with the given UUID exists
     */
    public SensorDTO getByUuid(UUID sensorUuid) {
        Sensor sensor = sensorRepository.findBySensorUuid(sensorUuid)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Sensor not found: " + sensorUuid));
        return SensorDTO.fromEntity(sensor);
    }

    /**
     * Creates a new sensor and stores it in the database.
     * Before creating the sensor, checks whether the serial number is already in use.
     * @param dto SensorDTO containing the details of the new sensor
     * @return Created SensorDTO
     * @throws ResponseStatusException if a sensor with the same serial number already exists
     */
    public SensorDTO create(SensorDTO dto) {
        if (sensorRepository.existsBySerialNumber(dto.serialNumber())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Sensor already exists with serial: " + dto.serialNumber());
        }
        Sensor sensor = SensorDTO.toNewEntity(dto);
        Sensor saved = sensorRepository.save(sensor);
        return SensorDTO.fromEntity(saved);
    }

    /**
     * Updates an existing sensor identified by its UUID.
     * @param sensorUuid UUID of the sensor to update
     * @param dto SensorDTO containing the updated values
     * @return Updated SensorDTO
     * @throws ResponseStatusException if the sensor is not found
     */
    public SensorDTO update(UUID sensorUuid, SensorDTO dto) {
        Sensor existing = sensorRepository.findBySensorUuid(sensorUuid)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Sensor not found: " + sensorUuid));
        SensorDTO.applyToEntity(existing, dto);
        Sensor updated = sensorRepository.save(existing);
        return SensorDTO.fromEntity(updated);
    }

    /**
     * Deletes a sensor identified by its UUID.
     *
     * @param sensorUuid UUID of the sensor to delete
     * @return Success message as String
     * @throws ResponseStatusException if the sensor does not exist
     */
    public String delete(UUID sensorUuid) {
        Sensor existing = sensorRepository.findBySensorUuid(sensorUuid)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Sensor not found: " + sensorUuid));
        sensorRepository.delete(existing);
        return "Sensor " + sensorUuid + " deleted successfully";
    }

    /**
     * Retrieves a sensor by its serial number,
     * ensuring that it belongs to a farm owned by the authenticated user.
     *
     * @param serialNumber  Serial number of the sensor to retrieve
     * @param userKeycloakId Keycloak ID of the authenticated user (from JWT)
     * @return SensorDTO if found and owned by the user
     * @throws ResponseStatusException if not found or unauthorized
     */
//    public SensorDTO getSensorBySerialAndUser(String serialNumber, String userKeycloakId) {
//        // Find sensor by serial number
//        Sensor sensor = sensorRepository.findBySerialNumber(serialNumber)
//                .orElseThrow(() -> new ResponseStatusException(
//                        HttpStatus.NOT_FOUND, "Sensor not found: " + serialNumber));
//
//        // Verify the sensor is linked to a farm owned by the authenticated user
//        boolean isOwnedByUser = sensorRepository.existsBySerialNumberAndFarmSensors_Farm_Owner_KeycloakId(
//                serialNumber, userKeycloakId);
//
//        if (!isOwnedByUser) {
//            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
//                    "Sensor does not belong to any farm owned by the authenticated user");
//        }
//
//        return SensorDTO.fromEntity(sensor);
//    }

    /**
     * Retrieves all sensors belonging to a specific farm owned by the authenticated user.
     *
     * @param farmUuid UUID of the farm
     * @param userKeycloakId Keycloak ID of the authenticated user (from JWT)
     * @return List of SensorDTOs belonging to that farm
     * @throws ResponseStatusException if the farm is not owned by the user or has no sensors
     */
//    public List<SensorDTO> getSensorsByFarmAndUser(UUID farmUuid, String userKeycloakId) {
//        boolean isOwnedByUser = sensorRepository
//                .existsByFarmSensors_Farm_UuidAndFarmSensors_Farm_Owner_KeycloakId(farmUuid, userKeycloakId);
//
//        if (!isOwnedByUser) {
//            throw new ResponseStatusException(
//                    HttpStatus.FORBIDDEN,
//                    "Farm does not belong to the authenticated user"
//            );
//        }
//        List<Sensor> sensors = sensorRepository.findAllByFarmSensors_Farm_Uuid(farmUuid);
//
//        if (sensors.isEmpty()) {
//            throw new ResponseStatusException(
//                    HttpStatus.NOT_FOUND,
//                    "No sensors found for farm: " + farmUuid
//            );
//        }
//        return sensors.stream()
//                .map(SensorDTO::fromEntity)
//                .collect(Collectors.toList());
//    }


}