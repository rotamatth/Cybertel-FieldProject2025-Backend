package cybertel.fieldproject.backend.controllers;

import cybertel.fieldproject.backend.DTOs.SensorDTO;
import cybertel.fieldproject.backend.entities.FarmSensor;
import cybertel.fieldproject.backend.entities.Sensor;
import cybertel.fieldproject.backend.services.FarmSensorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

/**
 * REST controller managing the link between farms and sensors.

 * All endpoints are nested under the farm resource, and ownership
 * is validated through the authenticated user's JWT (Keycloak subject).
 * Endpoints:
 *   GET /farms/{farmUuid}/sensors (→ list sensors of a farm)
 *   POST /farms/{farmUuid}/sensors/{serialNumber} (→ assign sensor to a farm)
 *   DELETE /farms/{farmUuid}/sensors/{farmSensorUuid} (→ remove the assigned sensor)
 */
@RestController
@RequestMapping("/farms/{farmUuid}/sensors")
public class FarmSensorController {

    private final FarmSensorService farmSensorService;
    public FarmSensorController(FarmSensorService farmSensorService) {
        this.farmSensorService = farmSensorService;
    }
    /**
     * Extracts the Keycloak subject (user ID) from the JWT token.
     * @param jwt JWT containing authentication details
     * @return Keycloak subject as a String
     */
    private String keycloakId(@AuthenticationPrincipal Jwt jwt) {
        if (jwt == null || jwt.getClaim("sub") == null) {
            throw new IllegalArgumentException("Missing 'sub' claim in JWT");
        }
        return jwt.getClaim("sub");
    }

    /**
     * GET /farms/{farmUuid}/sensors
     * Retrieves all sensors currently assigned to the specified farm
     * owned by the authenticated user.
     *
     * @param jwt current user's JWT (used for ownership verification)
     * @param farmUuid UUID of the farm
     * @return List of Sensor entities assigned to the farm
     */
    @GetMapping
    public ResponseEntity<List<SensorDTO>> getFarmSensors(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID farmUuid) {
        List<Sensor> sensors = farmSensorService.getSensorsByFarm(keycloakId(jwt), farmUuid);
        return ResponseEntity.ok(sensors);
    }

    /**
     * POST /farms/{farmUuid}/sensors/{serialNumber}
     * Assigns an existing sensor to a farm owned by the current user.
     *
     * @param jwt current user's JWT
     * @param farmUuid UUID of the farm
     * @param serialNumber serial number of the sensor
     * @return Created FarmSensor entity representing the new assignment
     */
    @PostMapping("/{serialNumber}")
    public ResponseEntity<String> assignSensor(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID farmUuid, @PathVariable String serialNumber) {
        farmSensorService.assignSensorToFarm(keycloakId(jwt), farmUuid, serialNumber);
        return ResponseEntity.status(HttpStatus.CREATED).body("created successfully");
    }

    /**
     * DELETE /farms/{farmUuid}/sensors/{farmSensorUuid}
     * Unassigns a sensor from the farm by removing the FarmSensor link.
     * Ensures the assignment belongs to the authenticated user.
     *
     * @param jwt current user's JWT
     * @param farmUuid UUID of the farm
     * @param farmSensorUuid UUID of the assignment to delete
     * @return 204 NO CONTENT on success
     */
    @DeleteMapping("/{farmSensorUuid}")
    public ResponseEntity<String> unassignSensor(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID farmUuid, @PathVariable UUID farmSensorUuid) {
        farmSensorService.unassignSensor(keycloakId(jwt), farmSensorUuid);
        return ResponseEntity.noContent().build();
    }
}