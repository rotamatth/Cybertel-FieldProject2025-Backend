package cybertel.fieldproject.backend.services.impl;

import cybertel.fieldproject.backend.dto.SensorDto;
import cybertel.fieldproject.backend.entities.FarmEntity;
import cybertel.fieldproject.backend.entities.SensorEntity;
import cybertel.fieldproject.backend.repositories.SensorRepository;
import cybertel.fieldproject.backend.services.FarmService;
import cybertel.fieldproject.backend.services.SensorService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class SensorServiceImpl implements SensorService {

    private final SensorRepository sensorRepository;
    private final FarmService farmService;

    public SensorServiceImpl(SensorRepository sensorRepository, FarmService farmService) {
        this.sensorRepository = sensorRepository;
        this.farmService = farmService;
    }

    @Override
    public List<SensorDto> getSensorsForFarm(Long farmId, String username) {
        farmService.getFarmForUser(farmId, username);
        return sensorRepository.findByFarmIdAndFarmOwnerUsername(farmId, username).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public SensorDto createSensor(SensorDto sensorDto, String username) {
        FarmEntity farm = farmService.getFarmForUser(sensorDto.getFarmId(), username);
        SensorEntity sensor = new SensorEntity();
        sensor.setType(sensorDto.getType());
        sensor.setFarm(farm);
        SensorEntity saved = sensorRepository.save(sensor);
        return toDto(saved);
    }

    private SensorDto toDto(SensorEntity sensor) {
        SensorDto dto = new SensorDto();
        dto.setId(sensor.getId());
        dto.setType(sensor.getType());
        dto.setFarmId(sensor.getFarm().getId());
        return dto;
    }
}
