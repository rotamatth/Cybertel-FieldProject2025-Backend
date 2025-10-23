package cybertel.fieldproject.backend.services;

import cybertel.fieldproject.backend.DTOs.FarmDTO;
import cybertel.fieldproject.backend.entities.Farm;
import cybertel.fieldproject.backend.entities.User;
import cybertel.fieldproject.backend.repositories.FarmRepository;
import cybertel.fieldproject.backend.repositories.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service class responsible for managing Farm entities.
 * Provides CRUD operations and enforces ownership through Keycloak ID.
 */
@Service
@Transactional
public class FarmService {

    private final FarmRepository farmRepository;
    private final UserRepository userRepository;

    public FarmService(FarmRepository farmRepository, UserRepository userRepository) {
        this.farmRepository = farmRepository;
        this.userRepository = userRepository;
    }

    /**
     * Retrieves all farms owned by the authenticated user.
     * @param keycloakUserId Keycloak subject ID
     * @return List of FarmDTOs
     */
    @Transactional(readOnly = true)
    public List<FarmDTO> getFarmsByUser(String keycloakUserId) {
        return farmRepository.findByUser_KeycloakId(keycloakUserId)
                .stream()
                .map(FarmDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a single farm by UUID, validating ownership.
     * @param keycloakUserId Keycloak subject ID
     * @param farmUuid UUID of the farm
     * @return FarmDTO
     */
    @Transactional(readOnly = true)
    public FarmDTO getFarmByUuid(String keycloakUserId, UUID farmUuid) {
        Farm farm = farmRepository.findByFarmUuidAndUser_KeycloakId(farmUuid, keycloakUserId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Farm not found or not owned by current user"));
        return FarmDTO.fromEntity(farm);
    }

    /**
     * Creates a new farm for the authenticated user.
     * @param keycloakUserId Keycloak subject ID
     * @param dto FarmDTO with farm data
     * @return Created FarmDTO
     */
    public FarmDTO createFarm(String keycloakUserId, FarmDTO dto) {
        User owner = userRepository.findByKeycloakId(keycloakUserId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        // IMPORTANT: use the public Farm (User, farmName, lat, lon) constructor via DTO helper
        Farm farm = FarmDTO.toNewEntity(owner, dto);
        Farm saved = farmRepository.save(farm);
        return FarmDTO.fromEntity(saved);
    }

    /**
     * Updates an existing farm owned by the user.
     * @param keycloakUserId Keycloak subject ID
     * @param farmUuid UUID of the farm
     * @param dto FarmDTO containing updates
     * @return Updated FarmDTO
     */
    public FarmDTO updateFarm(String keycloakUserId, UUID farmUuid, FarmDTO dto) {
        Farm existing = farmRepository.findByFarmUuidAndUser_KeycloakId(farmUuid, keycloakUserId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Farm not found or not owned by current user"));

        FarmDTO.applyToEntity(existing, dto);
        Farm updated = farmRepository.save(existing);
        return FarmDTO.fromEntity(updated);
    }

    /**
     * Deletes a farm owned by the authenticated user.
     * @param keycloakUserId Keycloak subject ID
     * @param farmUuid UUID of the farm to delete
     * @return Success message as a string
     */
    public String deleteFarm(String keycloakUserId, UUID farmUuid) {
        Farm farm = farmRepository.findByFarmUuidAndUser_KeycloakId(farmUuid, keycloakUserId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Farm not found or not owned by current user"));

        farmRepository.delete(farm);
        return "Farm '" + farm.getFarmName() + "' deleted successfully";
    }
}