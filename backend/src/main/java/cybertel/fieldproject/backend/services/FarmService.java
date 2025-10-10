package cybertel.fieldproject.backend.services;

import cybertel.fieldproject.backend.DTOs.FarmDTO;
import cybertel.fieldproject.backend.entities.Farm;
import cybertel.fieldproject.backend.entities.User;
import cybertel.fieldproject.backend.repositories.FarmRepository;
import cybertel.fieldproject.backend.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class FarmService {

    private final FarmRepository farmRepository;
    private final UserRepository userRepository;

    public FarmService(FarmRepository farmRepository, UserRepository userRepository) {
        this.farmRepository = farmRepository;
        this.userRepository = userRepository;
    }

    /** Get all farms belonging to a given user */
    public List<FarmDTO> getFarmsByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return farmRepository.findByUser(user)
                .stream()
                .map(f -> new FarmDTO(f.getId(), f.getName(), f.getLatitude(), f.getLongitude()))
                .toList();
    }

    /** Get a single farm belonging to a user
     * @param userId ID of the user who owns the farm
     * @param farmId ID of the farm to retrieve
     * @return FarmDTO representing the farm details
     * @throws IllegalArgumentException if the farm does not belong to the user
     * */
    public FarmDTO getFarm(Long userId, Long farmId) {
                userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Farm farm = farmRepository.findById(farmId)
                .orElseThrow(() -> new IllegalArgumentException("Farm not found"));
        if (!farm.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Farm does not belong to this user");
        }
        return new FarmDTO(farm.getId(), farm.getName(), farm.getLatitude(), farm.getLongitude());
    }

    /** Create a new farm for a user */
    public FarmDTO createFarm(Long userId, FarmDTO request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (farmRepository.existsByUserAndName(user, request.getName())) {
            throw new IllegalArgumentException("Farm with this name already exists for this user");
        }

        Farm farm = new Farm(user, request.getName(), request.getLatitude(), request.getLongitude());
        farmRepository.save(farm);

        return new FarmDTO(farm.getId(), farm.getName(), farm.getLatitude(), farm.getLongitude());
    }

    /** Update farm details */
    public FarmDTO updateFarm(Long userId, Long farmId, FarmDTO request) {
        Farm farm = farmRepository.findById(farmId)
                .orElseThrow(() -> new IllegalArgumentException("Farm not found"));

        if (!farm.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Farm does not belong to this user");
        }

        farm.setName(request.getName());
        farm.setLatitude(request.getLatitude());
        farm.setLongitude(request.getLongitude());
        return new FarmDTO(farm.getId(), farm.getName(), farm.getLatitude(), farm.getLongitude());
    }

    /** Delete a farm only if owned by the user */
    public void deleteFarm(Long userId, Long farmId) {
        Farm farm = farmRepository.findById(farmId)
                .orElseThrow(() -> new IllegalArgumentException("Farm not found"));

        if (!farm.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Farm does not belong to this user");
        }

        farmRepository.delete(farm);
    }
}