package cybertel.fieldproject.backend.controllers;

import cybertel.fieldproject.backend.dto.UserInfoDto;
import cybertel.fieldproject.backend.entities.UserEntity;
import cybertel.fieldproject.backend.exception.ResourceNotFoundException;
import cybertel.fieldproject.backend.repositories.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/info")
    public ResponseEntity<UserInfoDto> userInfo() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        UserInfoDto dto = new UserInfoDto(user.getId(), user.getUsername(), user.getEmail(), user.getRoles());
        return ResponseEntity.ok(dto);
    }
}
