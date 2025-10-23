package cybertel.fieldproject.backend.DTOs;

import cybertel.fieldproject.backend.entities.FarmSensor;

public record FarmSensorDTO (
        String serialNumber,
        String sensorName

) {
    public static FarmSensorDTO from(FarmSensor farmSensor) {
        return new FarmSensorDTO(
                farmSensor.getSensor().getSerialNumber(),
                farmSensor.getSensorName()
        );
    }


}




