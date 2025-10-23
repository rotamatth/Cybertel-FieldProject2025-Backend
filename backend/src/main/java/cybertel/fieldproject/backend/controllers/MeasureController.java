package cybertel.fieldproject.backend.controllers;

import cybertel.fieldproject.backend.DTOs.MeasureDTO;
import cybertel.fieldproject.backend.entities.Measure;
import cybertel.fieldproject.backend.services.MeasureService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/measures")
public class MeasureController {

    private final MeasureService measureService;

    public MeasureController(MeasureService measureService) {
        this.measureService = measureService;
    }

    @PostMapping
    public ResponseEntity<Measure> addMeasure(@RequestBody MeasureDTO dto, @AuthenticationPrincipal Jwt jwt) {
        Measure saved = measureService.saveMeasurement(dto, jwt.getClaimAsString("sub"));
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/sensors/{serialNumber}/latest")
    public ResponseEntity<List<Measure>> getLatestMeasurements(@PathVariable String serialNumber, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(measureService.getLatestMeasurements(serialNumber, jwt.getClaimAsString("sub")));
    }
}