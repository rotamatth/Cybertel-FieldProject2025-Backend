package cybertel.fieldproject.backend.services;

import cybertel.fieldproject.backend.dto.AuthResponse;
import cybertel.fieldproject.backend.dto.LoginRequest;
import cybertel.fieldproject.backend.dto.RegisterRequest;
import cybertel.fieldproject.backend.entities.UserEntity;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    UserEntity syncUserFromJwt(String token);
}
