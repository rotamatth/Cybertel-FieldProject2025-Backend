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
 * REST controller managing Farm resources for the authenticated user (resolved from JWT).
 * Endpoints:
 *   GET    /farms            → list farms of current user
 *   GET    /farms/{farmId}   → get a specific farm (owned by current user)
 *   POST   /farms            → create a farm for current user
 *   PUT    /farms/{farmId}   → update a farm (owned by current user)
 *   DELETE /farms/{farmId}   → delete a farm (owned by current user)
 */

@RestController
@RequestMapping("/farms")
public class FarmController {
    /** Service for managing farms. */
    private final FarmService farmService;

    /** Constructor.
     * @param farmService Service for managing farms.
     * */
    public FarmController(FarmService farmService) {
        this.farmService = farmService;
    }

    /**
     * Extracts the Keycloak subject (UUID) from the authenticated user's JWT token.
     *
     * @param jwt JWT token containing user authentication details
     * @return the Keycloak subject (UUID) as a string
     * @throws IllegalArgumentException if the JWT does not contain the required {@code sub} claim
     */
    private String currentUserId(Jwt jwt) {
        // Keycloak 'sub' is a UUID string in standard setups
        return jwt.getClaimAsString("sub");
    }

    /**
     * Retrieves all farms belonging to the currently authenticated user.
     *
     * @param jwt JWT token containing user authentication details
     * @return {@link ResponseEntity} containing a list of {@link FarmDTO} objects representing the user's farms
     * @throws IllegalArgumentException if the JWT is invalid or missing the {@code sub} claim
     */
    @GetMapping
    public ResponseEntity<List<FarmDTO>> getFarms(@AuthenticationPrincipal Jwt jwt) {
        String userId = currentUserId(jwt);
        return ResponseEntity.ok(farmService.getFarmsByUser(userId));
    }

    /**
     * Retrieves a specific farm owned by the authenticated user.
     *
     * @param jwt JWT token containing user authentication details
     * @param farmUuid UUID of the farm to retrieve
     * @return {@link ResponseEntity} containing the {@link FarmDTO} representing the requested farm
     * @throws IllegalArgumentException if the farm does not exist or is not owned by the user
     */
    @GetMapping("/{farmUuid}")
    public ResponseEntity<FarmDTO> getFarm(@PathVariable UUID farmUuid, @AuthenticationPrincipal Jwt jwt) {
        String userId = currentUserId(jwt);
        return ResponseEntity.ok(farmService.getFarm(userId, farmUuid));
    }

    /**
     * Creates a new farm for the authenticated user.
     *
     * @param jwt JWT token containing user authentication details
     * @param request {@link FarmDTO} containing the farm’s name, latitude, and longitude
     * @return {@link ResponseEntity} containing the created {@link FarmDTO} with its generated UUID
     * @throws IllegalArgumentException if a farm with the same name already exists for this user
     */
    @PostMapping
    public ResponseEntity<FarmDTO> createFarm(@RequestBody FarmDTO request, @AuthenticationPrincipal Jwt jwt) {
        String userId = currentUserId(jwt);
        FarmDTO created = farmService.createFarm(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Updates an existing farm owned by the authenticated user.
     *
     * @param jwt JWT token containing user authentication details
     * @param farmUuid UUID of the farm to update
     * @param request {@link FarmDTO} containing updated name and coordinates
     * @return {@link ResponseEntity} containing the updated {@link FarmDTO}
     * @throws IllegalArgumentException if the farm does not exist, is not owned by the user, or if another farm with the same name already exists for this user
     */
    @PutMapping("/{farmUuid}")
    public ResponseEntity<FarmDTO> updateFarm(@PathVariable UUID farmUuid, @RequestBody FarmDTO request, @AuthenticationPrincipal Jwt jwt) {
        String userId = currentUserId(jwt);
        return ResponseEntity.ok(farmService.updateFarm(userId, farmUuid, request));
    }

    /**
     * Deletes an existing farm owned by the authenticated user.
     *
     * @param jwt JWT token containing user authentication details
     * @param farmUuid UUID of the farm to delete
     * @return {@link ResponseEntity} with HTTP 204 No Content if deletion is successful
     * @throws IllegalArgumentException if the farm does not exist or is not owned by the user
     */
    @DeleteMapping("/{farmUuid}")
    public ResponseEntity<Void> deleteFarm(@PathVariable UUID farmUuid, @AuthenticationPrincipal Jwt jwt) {
        String userId = currentUserId(jwt);
        farmService.deleteFarm(userId, farmUuid);
        return ResponseEntity.noContent().build();
    }
}