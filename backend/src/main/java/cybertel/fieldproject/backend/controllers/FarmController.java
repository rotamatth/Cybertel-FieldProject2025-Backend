package cybertel.fieldproject.backend.controllers;

import cybertel.fieldproject.backend.DTOs.FarmDTO;
import cybertel.fieldproject.backend.services.FarmService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller managing Farm resources.
 * Endpoints follow the hierarchy:
 *   /users/{userId}/farms
 *     - List farms for a user
 *     - Create a new farm
 *     - Retrieve, update, or delete a specific farm
 */
@RestController
@RequestMapping("/users/{userId}/farms")
public class FarmController {

    private final FarmService farmService;

    public FarmController(FarmService farmService) {
        this.farmService = farmService;
    }

    /**
     * GET /users/{userId}/farms
     * Retrieves all farms belonging to a specific user.
     *
     * @param userId ID of the user who owns the farms
     * @return List of FarmDTO representing the user's farms
     */
    @GetMapping
    public ResponseEntity<List<FarmDTO>> getFarms(@PathVariable Long userId) {
        return ResponseEntity.ok(farmService.getFarmsByUser(userId));
    }

    /**
     * GET /users/{userId}/farms/{farmId}
     *
     * Retrieves a specific farm owned by the given user.
     *
     * @param userId ID of the user who owns the farm
     * @param farmId ID of the farm to retrieve
     * @return FarmDTO representing the farm details
     */
    @GetMapping("/{farmId}")
    public ResponseEntity<FarmDTO> getFarm(@PathVariable Long userId, @PathVariable Long farmId) {
        return ResponseEntity.ok(farmService.getFarm(userId, farmId));
    }

    /**
     * POST /users/{userId}/farms
     *
     * Creates a new farm for the specified user.
     *
     * @param userId ID of the user who will own the new farm
     * @param request FarmDTO containing name, latitude, and longitude
     * @return The created FarmDTO with its generated ID
     */
    @PostMapping
    public ResponseEntity<FarmDTO> createFarm(@PathVariable Long userId, @RequestBody FarmDTO request) {
        FarmDTO created = farmService.createFarm(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created); //false positive warning, vulnerable to XSS
    }

    /**
     * PUT /users/{userId}/farms/{farmId}
     *
     * Updates an existing farm owned by the specified user.
     *
     * @param userId ID of the user who owns the farm
     * @param farmId ID of the farm to update
     * @param request FarmDTO with updated name and/or coordinates
     * @return Updated FarmDTO
     */
    @PutMapping("/{farmId}")
    public ResponseEntity<FarmDTO> updateFarm(
            @PathVariable Long userId,
            @PathVariable Long farmId,
            @RequestBody FarmDTO request) {
        return ResponseEntity.ok(farmService.updateFarm(userId, farmId, request));
    }

    /**
     * DELETE /users/{userId}/farms/{farmId}
     *
     * Deletes a farm owned by the specified user.
     *
     * @param userId ID of the user who owns the farm
     * @param farmId ID of the farm to delete
     * @return HTTP 204 No Content
     */
    @DeleteMapping("/{farmId}")
    public ResponseEntity<Void> deleteFarm(@PathVariable Long userId, @PathVariable Long farmId) {
        farmService.deleteFarm(userId, farmId);
        return ResponseEntity.noContent().build();
    }
}