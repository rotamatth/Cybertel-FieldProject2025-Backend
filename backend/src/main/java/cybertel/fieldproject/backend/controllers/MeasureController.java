package cybertel.fieldproject.backend.controllers;

import cybertel.fieldproject.backend.DTOs.MeasureDTO;
import cybertel.fieldproject.backend.entities.Measure;
import cybertel.fieldproject.backend.services.MeasureService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for managing {@link Measure} resources.

 * Provides endpoints to record new sensor measurements and retrieve
 * recent measurement data for a specific sensor. All endpoints require
 * user authentication via Keycloak JWT tokens.
 */
@RestController
@RequestMapping("/measures")
public class MeasureController {

    private final MeasureService measureService;

    /**
     * Constructs a new {@code MeasureController} with the required service dependency.
     *
     * @param measureService the {@link MeasureService} used for measurement persistence and retrieval
     */
    public MeasureController(MeasureService measureService) {
        this.measureService = measureService;
    }

//    /**
//     * Creates and saves a new measurement record associated with an authenticated user’s sensor.
//
//     * The sensor ownership is validated via the Keycloak user ID obtained from the JWT token.
//     *
//     * @param dto immutable {@link MeasureDTO} containing measurement details
//     * @param jwt the {@link Jwt} authentication token containing the user’s Keycloak ID
//     * @return a {@link ResponseEntity} containing the saved {@link Measure} entity
//     */
//    @PostMapping
//    public ResponseEntity<Measure> addMeasure(
//            @RequestBody MeasureDTO dto,
//            @AuthenticationPrincipal Jwt jwt
//    ) {
//        Measure saved = measureService.saveMeasurement(dto, jwt.getClaimAsString("sub"));
//        return ResponseEntity.ok(saved);
//    }

    /**
     * Retrieves the latest 10 measurements for a specific sensor owned by the authenticated user.

     * The user identity is verified using the Keycloak ID from the provided JWT token.
     *
     * @param serialNumber the UUID string identifying the sensor
     * @param jwt the {@link Jwt} authentication token containing the user’s Keycloak ID
     * @return a {@link ResponseEntity} containing a list of recent {@link Measure} entities
     */
    @GetMapping("/sensors/{serialNumber}/latest")
    public ResponseEntity<List<MeasureDTO>> getLatestMeasurements(
            @PathVariable String serialNumber,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity.ok(
                measureService.getLatestMeasurements(serialNumber, jwt.getClaimAsString("sub"))
        );
    }

    /**
     * Retrieves all measurements for a specific sensor owned by the authenticated user.

     * The user identity is verified using the Keycloak ID from the provided JWT token.
     *
     * @param serialNumber the UUID string identifying the sensor
     * @param jwt the {@link Jwt} authentication token containing the user’s Keycloak ID
     * @return a {@link ResponseEntity} containing a list of recent {@link Measure} entities
     */
    @GetMapping("/sensors/{serialNumber}/all_measurements")
    public ResponseEntity<List<MeasureDTO>> getAllMeasurements(
            @PathVariable String serialNumber,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity.ok(
                measureService.getAllMeasurements(serialNumber, jwt.getClaimAsString("sub"))
        );
    }
}