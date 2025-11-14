package cybertel.fieldproject.backend.services;

import cybertel.fieldproject.backend.DTOs.FarmSensorDTO;
import cybertel.fieldproject.backend.entities.Farm;
import cybertel.fieldproject.backend.entities.FarmSensor;
import cybertel.fieldproject.backend.entities.Sensor;
import cybertel.fieldproject.backend.repositories.FarmRepository;
import cybertel.fieldproject.backend.repositories.FarmSensorRepository;
import cybertel.fieldproject.backend.repositories.SensorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

/**
 * Service class handling the coupling between farms and sensors.
 * Enforces ownership and data integrity:
 * - A farm must belong to the authenticated user
 * - A sensor can be assigned to at most one farm at a time
 */
@Service
@Transactional
public class FarmSensorService {

    private final FarmRepository farmRepository;
    private final SensorRepository sensorRepository;
    private final FarmSensorRepository farmSensorRepository;

    public FarmSensorService(FarmRepository farmRepository, SensorRepository sensorRepository, FarmSensorRepository farmSensorRepository) {
        this.farmRepository = farmRepository;
        this.sensorRepository = sensorRepository;
        this.farmSensorRepository = farmSensorRepository;
    }

    /**
     * Assigns an existing sensor (by serial number) to the given farm (by UUID).
     * The farm must belong to the authenticated user.
     *
     * @param keycloakUserId Keycloak subject ID (from JWT)
     * @param farmUuid UUID of the farm
     * @param body DTO containing the sensor serial number and optional name
     * @return success message with succeeded assignment otherwise an error message
     * @throws ResponseStatusException if the farm or the sensor not being found, or if already assigned
     */

    //TODO: add and update the avarage of the farm pinpoint
    public String assignSensorToFarm(String keycloakUserId, UUID farmUuid, FarmSensorDTO body) {
        Farm farm = farmRepository.findByFarmUuidAndUser_KeycloakId(farmUuid, keycloakUserId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Farm not found or not owned by current user"));

        Sensor sensor = sensorRepository.findBySerialNumber(body.serialNumber())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Sensor not found"));

        if (farmSensorRepository.existsBySensor(sensor)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Sensor already assigned to another farm");
        }

        FarmSensor farmSensor = new FarmSensor(farm, sensor, body.sensorName());
        farmSensorRepository.save(farmSensor);
        return "Sensor '" + body.serialNumber() + "' assigned successfully to farm " + farmUuid;
    }

    /**
     * Retrieves all sensors assigned to a given farm owned by the current user.
     *
     * @param keycloakUserId Keycloak subject ID (from JWT)
     * @param farmUuid UUID of the farm
     * @return List of FarmSensorDTOs assigned to the farm
     */
    @Transactional(readOnly = true)
    public List<FarmSensorDTO> getSensorsByFarm(String keycloakUserId, UUID farmUuid) {
        Farm farm = farmRepository.findByFarmUuidAndUser_KeycloakId(farmUuid, keycloakUserId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Farm not found or not owned by current user"));

        return farmSensorRepository.findByFarm(farm)
                .stream()
                .map(FarmSensorDTO::from)
                .toList();
    }

    /**
     * Removes a sensor assignment from a farm.
     * Ownership is validated based on the farm linked to the assignment.
     *
     * @param keycloakUserId Keycloak subject ID (from JWT)
     * @param farmSensorUuid UUID of the assignment
     * @return success message
     * @throws ResponseStatusException if not found or unauthorized
     */
    public String unassignSensor(String keycloakUserId, UUID farmSensorUuid) {
        FarmSensor assignment = farmSensorRepository.findByFarmSensorUuid(farmSensorUuid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Assignment not found"));

        // Verify farm ownership
        farmRepository.findByFarmUuidAndUser_KeycloakId(
                        assignment.getFarm().getFarmUuid(), keycloakUserId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Assignment does not belong to current user"));

        farmSensorRepository.delete(assignment);
        return "Sensor unassigned successfully (assignment: " + farmSensorUuid + ")";
    }
}