package cybertel.fieldproject.backend.controllers;

import cybertel.fieldproject.backend.dto.SensorDto;
import cybertel.fieldproject.backend.services.SensorService;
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
public class SensorController {

    private final SensorService sensorService;

    public SensorController(SensorService sensorService) {
        this.sensorService = sensorService;
    }

    @GetMapping("/{farmId}")
    public ResponseEntity<List<SensorDto>> getSensors(@PathVariable Long farmId) {
        String username = getCurrentUsername();
        return ResponseEntity.ok(sensorService.getSensorsForFarm(farmId, username));
    }

    @PostMapping
    public ResponseEntity<SensorDto> createSensor(@Valid @RequestBody SensorDto sensorDto) {
        String username = getCurrentUsername();
        return ResponseEntity.ok(sensorService.createSensor(sensorDto, username));
    }

    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }
}
