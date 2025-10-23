package cybertel.fieldproject.backend.services;

import cybertel.fieldproject.backend.DTOs.MeasureDTO;
import cybertel.fieldproject.backend.entities.Measure;
import cybertel.fieldproject.backend.entities.MeasurementType;
import cybertel.fieldproject.backend.entities.Sensor;
import cybertel.fieldproject.backend.repositories.MeasureRepository;
import cybertel.fieldproject.backend.repositories.MeasurementTypeRepository;
import cybertel.fieldproject.backend.repositories.SensorRepository;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class MeasureService {

    private final MeasureRepository measureRepository;
    private final SensorRepository sensorRepository;
    private final MeasurementTypeRepository measurementTypeRepository;

    public MeasureService(MeasureRepository measureRepository, SensorRepository sensorRepository, MeasurementTypeRepository measurementTypeRepository) {
        this.measureRepository = measureRepository;
        this.sensorRepository = sensorRepository;
        this.measurementTypeRepository = measurementTypeRepository;
    }

    @Transactional
    public Measure saveMeasurement(MeasureDTO dto, String keycloakUserId) {
        Sensor sensor = sensorRepository.findBySensorUuidAndUserId(UUID.fromString(dto.serialNumber()), keycloakUserId)
                .orElseThrow(() -> new IllegalArgumentException("Sensor not found: " + dto.serialNumber()));

        MeasurementType type = measurementTypeRepository.findByNameIgnoreCase(dto.measurementType())
                .orElseThrow(() -> new IllegalArgumentException("Measurement type not found: " + dto.measurementType()));

        Measure measure = new Measure();
        measure.setSensor(sensor);
        measure.setMeasurementType(type);
        measure.setValue(BigDecimal.valueOf(dto.value()));
        measure.setRecordedAt(dto.recordedAt() != null ? dto.recordedAt() : LocalDateTime.now());

        return measureRepository.save(measure);
    }

    public List<Measure> getLatestMeasurements(String serialNumber, String keycloakUserId) {
        sensorRepository.findBySensorUuidAndUserId(UUID.fromString(serialNumber), keycloakUserId)
                .orElseThrow(() -> new IllegalArgumentException("Sensor not found: " + serialNumber));
        return measureRepository.findTop10BySensor_SerialNumberOrderByRecordedAtDesc(serialNumber);
    }
}