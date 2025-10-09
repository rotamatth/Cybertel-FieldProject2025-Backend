package cybertel.fieldproject.backend.DTOs;

import cybertel.fieldproject.backend.entities.User;

public record UserDTO(
        String email,
        String username,
        String firstName,
        String lastName
) {
    public static UserDTO fromEntity(User user) {
        if (user == null) return null;
        return new UserDTO(

                user.getEmail(),
                user.getUsername(),
                user.getFirstName(),
                user.getLastName()
        );
    }
}