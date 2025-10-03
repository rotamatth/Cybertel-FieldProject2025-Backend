package cybertel.fieldproject.backend.controllers;

import cybertel.fieldproject.backend.dto.SensorDataDto;
import cybertel.fieldproject.backend.services.SensorDataService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/sensors")
public class SensorDataController {

    private final SensorDataService sensorDataService;

    public SensorDataController(SensorDataService sensorDataService) {
        this.sensorDataService = sensorDataService;
    }

    @GetMapping("/{sensorId}/data")
    public ResponseEntity<List<SensorDataDto>> getSensorData(@PathVariable Long sensorId) {
        String username = getCurrentUsername();
        return ResponseEntity.ok(sensorDataService.getSensorData(sensorId, username));
    }

    @PostMapping("/{sensorId}/data")
    public ResponseEntity<SensorDataDto> addSensorData(@PathVariable Long sensorId,
                                                       @Valid @RequestBody SensorDataDto sensorDataDto) {
        String username = getCurrentUsername();
        return ResponseEntity.ok(sensorDataService.addSensorData(sensorId, sensorDataDto, username));
    }

    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }
}
