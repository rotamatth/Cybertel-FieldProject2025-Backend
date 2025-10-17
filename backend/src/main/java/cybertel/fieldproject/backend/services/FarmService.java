package cybertel.fieldproject.backend.services;

import cybertel.fieldproject.backend.DTOs.FarmDTO;
import cybertel.fieldproject.backend.entities.Farm;
import cybertel.fieldproject.backend.entities.User;
import cybertel.fieldproject.backend.repositories.FarmRepository;
import cybertel.fieldproject.backend.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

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
     * Retrieves all farms owned by the specified user.
     *
     * @param userId Keycloak ID of the user whose farms should be retrieved
     * @return list of {@link FarmDTO} representing all farms belonging to the user
     * @throws IllegalArgumentException if the user does not exist
     */
    public List<FarmDTO> getFarmsByUser(String userId) {
        User user = userRepository.findByKeycloakId(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return farmRepository.findByUser(user)
                .stream()
                .map(f -> new FarmDTO(f.getFarmUuid(), f.getFarmName(), f.getLatitude(), f.getLongitude()))
                .toList();
    }

    /**
     * Retrieves a specific farm belonging to a given user.
     *
     * @param userId   Keycloak ID of the user who owns the farm
     * @param farmUuid UUID of the farm to retrieve
     * @return {@link FarmDTO} representing the requested farm
     * @throws IllegalArgumentException if the farm does not exist or does not belong to the user
     */
    public FarmDTO getFarm(String userId, UUID farmUuid) {
        // a single query enforces ownership AND identity
        Farm farm = farmRepository.findByFarmUuidAndUser_KeycloakId(farmUuid, userId)
                .orElseThrow(() -> new IllegalArgumentException("Farm not found or not owned by this user"));

        return new FarmDTO(farm.getFarmUuid(), farm.getFarmName(), farm.getLatitude(), farm.getLongitude());
    }

    /**
     * Creates a new farm associated with the specified user.
     *
     * @param userId  Keycloak ID of the user who will own the farm
     * @param request {@link FarmDTO} containing the farm’s name and coordinates
     * @return {@link FarmDTO} representing the newly created farm
     * @throws IllegalArgumentException if the user does not exist, or if a farm with the same name already exists for this user
     */
    public FarmDTO createFarm(String userId, FarmDTO request) {
        User user = userRepository.findByKeycloakId(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (farmRepository.existsByUser_KeycloakIdAndFarmName(userId, request.name())) {
            throw new IllegalArgumentException("Farm with this name already exists for this user");
        }

        Farm farm = new Farm(user, request.name(), request.latitude(), request.longitude());
        farmRepository.save(farm);

        return new FarmDTO(farm.getFarmUuid(), farm.getFarmName(), farm.getLatitude(), farm.getLongitude());
    }

    /**
     * Updates the details of an existing farm owned by the specified user.
     *
     * @param userId   Keycloak ID of the user who owns the farm
     * @param farmUuid UUID of the farm to update
     * @param request  {@link FarmDTO} containing updated name and coordinates
     * @return {@link FarmDTO} representing the updated farm
     * @throws IllegalArgumentException if the farm does not exist, does not belong to the user, or if the new name is already in use by another farm of the same user
     */
    public FarmDTO updateFarm(String userId, UUID farmUuid, FarmDTO request) {
        Farm farm = farmRepository.findByFarmUuidAndUser_KeycloakId(farmUuid, userId)
                .orElseThrow(() -> new IllegalArgumentException("Farm not found or not owned by this user"));

        // optional: prevent renaming to an existing name for this owner
        if (!farm.getFarmName().equals(request.name())
                && farmRepository.existsByUser_KeycloakIdAndFarmName(userId, request.name())) {
            throw new IllegalArgumentException("Farm with this name already exists for this user");
        }

        farm.setFarmName(request.name());
        farm.setLatitude(request.latitude());
        farm.setLongitude(request.longitude());

        return new FarmDTO(farm.getFarmUuid(), farm.getFarmName(), farm.getLatitude(), farm.getLongitude());
    }

    /**
     * Deletes a farm owned by the specified user.
     * Ensures that the user can only delete their own farms.
     *
     * @param userId   Keycloak ID of the user who owns the farm
     * @param farmUuid UUID of the farm to delete
     * @throws IllegalArgumentException if the farm does not exist or does not belong to the user
     */
    public void deleteFarm(String userId, UUID farmUuid) {
        Farm farm = farmRepository.findByFarmUuidAndUser_KeycloakId(farmUuid, userId)
                .orElseThrow(() -> new IllegalArgumentException("Farm not found or not owned by this user"));

        farmRepository.delete(farm);
    }
}