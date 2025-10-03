package cybertel.fieldproject.backend.services.impl;

import cybertel.fieldproject.backend.dto.FarmDto;
import cybertel.fieldproject.backend.entities.FarmEntity;
import cybertel.fieldproject.backend.entities.UserEntity;
import cybertel.fieldproject.backend.exception.ResourceNotFoundException;
import cybertel.fieldproject.backend.repositories.FarmRepository;
import cybertel.fieldproject.backend.repositories.UserRepository;
import cybertel.fieldproject.backend.services.FarmService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class FarmServiceImpl implements FarmService {

    private final FarmRepository farmRepository;
    private final UserRepository userRepository;

    public FarmServiceImpl(FarmRepository farmRepository, UserRepository userRepository) {
        this.farmRepository = farmRepository;
        this.userRepository = userRepository;
    }

    @Override
    public List<FarmDto> getFarmsForUser(String username) {
        return farmRepository.findByOwnerUsername(username).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public FarmDto createFarm(String username, FarmDto farmDto) {
        UserEntity owner = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        FarmEntity farm = new FarmEntity();
        farm.setName(farmDto.getName());
        farm.setLocation(farmDto.getLocation());
        farm.setOwner(owner);
        FarmEntity savedFarm = farmRepository.save(farm);
        return toDto(savedFarm);
    }

    @Override
    public FarmEntity getFarmForUser(Long farmId, String username) {
        return farmRepository.findByIdAndOwnerUsername(farmId, username)
                .orElseThrow(() -> new ResourceNotFoundException("Farm not found"));
    }

    private FarmDto toDto(FarmEntity farm) {
        FarmDto dto = new FarmDto();
        dto.setId(farm.getId());
        dto.setName(farm.getName());
        dto.setLocation(farm.getLocation());
        return dto;
    }
}
