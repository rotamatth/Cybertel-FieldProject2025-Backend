package cybertel.fieldproject.backend.DTOs;

import cybertel.fieldproject.backend.entities.User;

public record UserDTO(
        String email,
        String username,
        String firstName,
        String lastName
) {
    /**
     * Creates a {@link UserDTO} from a {@link User} entity.
     * @param user User entity
     * @return UserDTO
     * @throws IllegalArgumentException if the user is null
     * */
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