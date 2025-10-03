package cybertel.fieldproject.backend.controllers;

import cybertel.fieldproject.backend.dto.FarmDto;
import cybertel.fieldproject.backend.services.FarmService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/farms")
public class FarmController {

    private final FarmService farmService;

    public FarmController(FarmService farmService) {
        this.farmService = farmService;
    }

    @GetMapping
    public ResponseEntity<List<FarmDto>> getFarms() {
        String username = getCurrentUsername();
        return ResponseEntity.ok(farmService.getFarmsForUser(username));
    }

    @PostMapping
    public ResponseEntity<FarmDto> createFarm(@Valid @RequestBody FarmDto farmDto) {
        String username = getCurrentUsername();
        return ResponseEntity.ok(farmService.createFarm(username, farmDto));
    }

    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }
}
