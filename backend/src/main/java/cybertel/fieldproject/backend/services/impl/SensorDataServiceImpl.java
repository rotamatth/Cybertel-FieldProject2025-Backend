package cybertel.fieldproject.backend.services.impl;

import cybertel.fieldproject.backend.dto.SensorDataDto;
import cybertel.fieldproject.backend.entities.SensorEntity;
import cybertel.fieldproject.backend.entities.SensorDataEntity;
import cybertel.fieldproject.backend.exception.ResourceNotFoundException;
import cybertel.fieldproject.backend.repositories.SensorDataRepository;
import cybertel.fieldproject.backend.repositories.SensorRepository;
import cybertel.fieldproject.backend.services.SensorDataService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class SensorDataServiceImpl implements SensorDataService {

    private final SensorDataRepository sensorDataRepository;
    private final SensorRepository sensorRepository;

    public SensorDataServiceImpl(SensorDataRepository sensorDataRepository, SensorRepository sensorRepository) {
        this.sensorDataRepository = sensorDataRepository;
        this.sensorRepository = sensorRepository;
    }

    @Override
    public List<SensorDataDto> getSensorData(Long sensorId, String username) {
        SensorEntity sensor = sensorRepository.findByIdAndFarmOwnerUsername(sensorId, username)
                .orElseThrow(() -> new ResourceNotFoundException("Sensor not found"));
        return sensorDataRepository.findBySensorIdOrderByTimestampDesc(sensor.getId()).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public SensorDataDto addSensorData(Long sensorId, SensorDataDto sensorDataDto, String username) {
        SensorEntity sensor = sensorRepository.findByIdAndFarmOwnerUsername(sensorId, username)
                .orElseThrow(() -> new ResourceNotFoundException("Sensor not found"));
        SensorDataEntity data = new SensorDataEntity();
        data.setSensor(sensor);
        data.setValue(sensorDataDto.getValue());
        data.setTimestamp(sensorDataDto.getTimestamp() != null ? sensorDataDto.getTimestamp() : LocalDateTime.now());
        SensorDataEntity saved = sensorDataRepository.save(data);
        return toDto(saved);
    }

    private SensorDataDto toDto(SensorDataEntity sensorData) {
        SensorDataDto dto = new SensorDataDto();
        dto.setId(sensorData.getId());
        dto.setValue(sensorData.getValue());
        dto.setTimestamp(sensorData.getTimestamp());
        return dto;
    }
}
