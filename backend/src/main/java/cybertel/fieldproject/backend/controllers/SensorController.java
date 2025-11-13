package cybertel.fieldproject.backend.controllers;

import cybertel.fieldproject.backend.DTOs.PinPointDTO;
import cybertel.fieldproject.backend.DTOs.SensorDTO;
import cybertel.fieldproject.backend.entities.Sensor;
import cybertel.fieldproject.backend.services.SensorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller managing Sensor resources.
 * Sensors are associated with a Farm.
 * Sensors can be created independently before being linked to a Farm.
 * Endpoints allow CRUD operations on sensors stored in the system.
 */
@RestController
@RequestMapping("/sensors")
public class SensorController {

    private final SensorService sensorService;

    public SensorController(SensorService sensorService) {
        this.sensorService = sensorService;
    }

    //TODO: Assign API to admin only
    /**
     * Creates a new sensor.
     * @param dto SensorDTO containing the sensor details for creating the sensor
     * @return created SensorDTO with generated UUID
     */
    @PostMapping
    public ResponseEntity<Sensor> createSensor(@RequestBody SensorDTO dto, @AuthenticationPrincipal Jwt jwt) {
        Sensor created = sensorService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    //TODO: Assign API to admin only
    /**
     * Updates an existing sensor.
     * Editable fields include:
     * - model
     * - active
     * - latitude
     * - longitude
     * @param sensorUuid UUID of the sensor to update
     * @param dto SensorDTO containing the updated values
     * @return Updated SensorDTO
     */
    @PutMapping("/{sensorUuid}")
    public ResponseEntity<Sensor> updateSensor(@PathVariable UUID sensorUuid, @RequestBody SensorDTO dto) {
        return ResponseEntity.ok(sensorService.update(sensorUuid, dto));
    }

    //TODO: Assign API to admin only
    /**
     * Deletes an existing sensor.
     * @param sensorUuid UUID of the sensor to delete
     * @return 200 OK with a success message
     */
    @DeleteMapping("/{sensorUuid}")
    public ResponseEntity<String> deleteSensor(@PathVariable UUID sensorUuid) {
        String message = sensorService.delete(sensorUuid);
        return ResponseEntity.ok(message);
    }


    /**
     * Retrieves all sensors assigned to a given farm,
     * but only if the farm belongs to the authenticated user.
     * Example:
     * GET /sensors/farms/{farmUuid}
     *
     * @param farmUuid UUID of the farm whose sensors should be listed
     * @param jwt the authenticated user's JWT
     * @return list of SensorDTOs if user owns the farm, otherwise 403 FORBIDDEN
     */
    @GetMapping("/farms/{farmUuid}")
    public ResponseEntity<List<SensorDTO>> getSensorsByFarmAndUser(@PathVariable UUID farmUuid, @AuthenticationPrincipal Jwt jwt) {
        String userKeycloakId = jwt.getClaimAsString("sub");
        List<SensorDTO> sensors = sensorService.getSensorsByFarmAndUser(farmUuid, userKeycloakId);
        return ResponseEntity.ok(sensors);
    }


    /**
     * Retrieves all sensors belonging to the authenticated user,
     * regardless of the farm they are assigned to.

     * This endpoint is mainly used for displaying sensors on a map
     * with their respective geolocations.
     *
     * @param jwt the authenticated user's JWT token
     * @return list of SensorDTOs representing all sensors owned by the user
     */
    @GetMapping("/me")
    public ResponseEntity<List<PinPointDTO>> getSensorsForAuthenticatedUser(@AuthenticationPrincipal Jwt jwt) {
        String userKeycloakId = jwt.getClaimAsString("sub");
        List<PinPointDTO> sensors = sensorService.getSensorsByUser(userKeycloakId);
        return ResponseEntity.ok(sensors);
    }


    //TODO: adding a new /endpoint to delete the coupling/sync form farm to FarmSensor and from FarmSensor to Sensor
}