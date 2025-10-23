package cybertel.fieldproject.backend.controllers;

import cybertel.fieldproject.backend.DTOs.FarmDTO;
import cybertel.fieldproject.backend.services.FarmService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for managing Farm resources.
 * Handles CRUD operations for farms owned by the authenticated user.
 *
 * Routes:
 *   GET    /users/farms
 *   GET    /users/farms/{farmUuid}
 *   POST   /users/farms
 *   PUT    /users/farms/{farmUuid}
 *   DELETE /users/farms/{farmUuid}
 */
@RestController
@RequestMapping("/users/farms")
public class FarmController {

    private final FarmService farmService;

    public FarmController(FarmService farmService) {
        this.farmService = farmService;
    }

    /**
     * Extracts the Keycloak subject ID from the JWT.
     * @param jwt JWT containing user info
     * @return Keycloak user ID
     */
    private String keycloakId(@AuthenticationPrincipal Jwt jwt) {
        if (jwt == null || jwt.getClaim("sub") == null)
            throw new IllegalArgumentException("Missing 'sub' claim in JWT");
        return jwt.getClaim("sub");
    }

    /**
     * Retrieves all farms owned by the current user.
     * @param jwt current user's JWT
     * @return List of FarmDTOs
     */
    @GetMapping
    public ResponseEntity<List<FarmDTO>> getFarms(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(farmService.getFarmsByUser(keycloakId(jwt)));
    }

    /**
     * Retrieves a specific farm by its UUID.
     * @param jwt current user's JWT
     * @param farmUuid UUID of the farm
     * @return FarmDTO
     */
    @GetMapping("/{farmUuid}")
    public ResponseEntity<FarmDTO> getFarm(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID farmUuid) {
        return ResponseEntity.ok(farmService.getFarmByUuid(keycloakId(jwt), farmUuid));
    }

    /**
     * Creates a new farm owned by the authenticated user.
     * @param jwt current user's JWT
     * @param dto FarmDTO containing new farm data
     * @return Created FarmDTO
     */
    @PostMapping
    public ResponseEntity<FarmDTO> createFarm(@AuthenticationPrincipal Jwt jwt, @RequestBody FarmDTO dto) {
        FarmDTO created = farmService.createFarm(keycloakId(jwt), dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Updates an existing farm.
     * @param jwt current user's JWT
     * @param farmUuid UUID of the farm
     * @param dto FarmDTO with updated values
     * @return Updated FarmDTO
     */
    @PutMapping("/{farmUuid}")
    public ResponseEntity<FarmDTO> updateFarm(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID farmUuid, @RequestBody FarmDTO dto) {
        return ResponseEntity.ok(farmService.updateFarm(keycloakId(jwt), farmUuid, dto));
    }

    /**
     * Deletes an existing farm.
     * @param jwt current user's JWT
     * @param farmUuid UUID of the farm
     * @return Success message as String
     */
    @DeleteMapping("/{farmUuid}")
    public ResponseEntity<String> deleteFarm(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID farmUuid) {
        String message = farmService.deleteFarm(keycloakId(jwt), farmUuid);
        return ResponseEntity.ok(message);
    }
}