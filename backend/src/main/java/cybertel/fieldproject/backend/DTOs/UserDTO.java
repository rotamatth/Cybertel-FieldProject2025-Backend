package cybertel.fieldproject.backend.DTOs;

import cybertel.fieldproject.backend.entities.User;

public class UserDTO {

    private Long id;
    private String keycloakId;
    private String email;
    private String username;
    private String firstName;
    private String lastName;

    public UserDTO() {
    }

    public UserDTO(Long id, String keycloakId, String email, String username, String firstName, String lastName) {
        this.id = id;
        this.keycloakId = keycloakId;
        this.email = email;
        this.username = username;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public static UserDTO fromEntity(User user) {
        return new UserDTO(
                user.getId(),
                user.getKeycloakId(),
                user.getEmail(),
                user.getUsername(),
                user.getFirstName(),
                user.getLastName()
        );
    }

    // getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getKeycloakId() {return keycloakId;}
    public void setKeycloakId(String keycloakId) {this.keycloakId = keycloakId;}

}
