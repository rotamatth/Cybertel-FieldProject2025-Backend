package cybertel.fieldproject.backend.DTOs;

import cybertel.fieldproject.backend.entities.User;

public record UserDTO(
        Long id,
        String keycloakId,
        String email,
        String username,
        String firstName,
        String lastName
) {
    public static UserDTO fromEntity(User user) {
        if (user == null) return null;
        return new UserDTO(
                user.getId(),
                user.getKeycloakId(),
                user.getEmail(),
                user.getUsername(),
                user.getFirstName(),
                user.getLastName()
        );
    }
}