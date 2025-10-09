package cybertel.fieldproject.backend.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import cybertel.fieldproject.backend.entities.User;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByKeycloakId(String keycloakId);

}