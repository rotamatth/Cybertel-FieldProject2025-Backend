package cybertel.fieldproject.backend.services;

import cybertel.fieldproject.backend.DTOs.UserDTO;
import cybertel.fieldproject.backend.entities.User;
import cybertel.fieldproject.backend.exception.UserAuthenticationException;
import cybertel.fieldproject.backend.repositories.UserRepository;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Sync the authenticated Keycloak user with the local database.
     * Uses the JWT `sub` claim as the unique keycloakId.
     */
    @Transactional
    public UserDTO syncAuthenticatedUser(Jwt jwt) {
        String keycloakId = jwt.getClaimAsString("sub");
        String username = jwt.getClaimAsString("preferred_username");
        String email = jwt.getClaimAsString("email");

        if (!StringUtils.hasText(keycloakId)) {
            throw new UserAuthenticationException("JWT missing 'sub' claim");
        }

        User user = userRepository.findByKeycloakId(keycloakId)
                .map(existing -> {
                    if (existing.updateFromJwt(jwt)) {
                        return userRepository.save(existing);
                    }
                    return existing;
                })
                .orElseGet(() -> userRepository.save(User.fromJwt(jwt)));

        return UserDTO.fromEntity(user);
    }

    public List<UserDTO> findAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(UserDTO::fromEntity)
                .toList();
    }

    public Optional<UserDTO> findById(Long id) {
        return userRepository.findById(id)
                .map(UserDTO::fromEntity);
    }
}