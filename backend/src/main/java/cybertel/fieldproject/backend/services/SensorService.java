package cybertel.fieldproject.backend.services;

import cybertel.fieldproject.backend.dto.SensorDto;

import java.util.List;

public interface SensorService {

    List<SensorDto> getSensorsForFarm(Long farmId, String username);

    SensorDto createSensor(SensorDto sensorDto, String username);
}
