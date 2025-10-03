package cybertel.fieldproject.backend.services;

import cybertel.fieldproject.backend.dto.SensorDataDto;

import java.util.List;

public interface SensorDataService {

    List<SensorDataDto> getSensorData(Long sensorId, String username);

    SensorDataDto addSensorData(Long sensorId, SensorDataDto sensorDataDto, String username);
}
