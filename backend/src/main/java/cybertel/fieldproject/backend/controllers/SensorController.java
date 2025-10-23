package cybertel.fieldproject.backend.controllers;

import cybertel.fieldproject.backend.DTOs.SensorDTO;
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
 *
 * Hierarchy (future extension):
 *   /users/farms/{farmUuid}/sensors
 *
 * For now, sensors are managed under the base path:
 *   /sensors
 */
@RestController
@RequestMapping("/sensors")
public class SensorController {

    private final SensorService sensorService;

    public SensorController(SensorService sensorService) {
        this.sensorService = sensorService;
    }

    //TODO: DELETE: usage only for development purposes
    /**
     * Retrieves the list of all sensors registered in the system.
     * @return a list of all sensor DTOs
     */
    @GetMapping
    public ResponseEntity<List<SensorDTO>> getAllSensors() {
        return ResponseEntity.ok(sensorService.getAllSensors());
    }

    /**
     * Retrieves a single sensor by its unique UUID identifier.
     * @param sensorUuid UUID of the sensor to retrieve
     * @return SensorDTO if found, otherwise 404 NOT FOUND
     */
    @GetMapping("/{sensorUuid}")
    public ResponseEntity<SensorDTO> getSensorByUuid(@PathVariable UUID sensorUuid) {
        return ResponseEntity.ok(sensorService.getByUuid(sensorUuid));
    }

    //TODO: Assign API to admin only
    /**
     * Creates a new sensor.
     * @param dto SensorDTO containing the sensor details for creating the sensor
     * @return created SensorDTO with generated UUID
     */
    @PostMapping
    public ResponseEntity<SensorDTO> createSensor(@RequestBody SensorDTO dto, @AuthenticationPrincipal Jwt jwt) {
        SensorDTO created = sensorService.create(dto);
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
    public ResponseEntity<SensorDTO> updateSensor(@PathVariable UUID sensorUuid, @RequestBody SensorDTO dto) {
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

    //TODO: adding a new /endpoint to delete the coupling/sync form farm to FarmSensor and from FarmSensor to Sensor
}