package cybertel.fieldproject.backend.repositories;

import cybertel.fieldproject.backend.entities.Farm;
import cybertel.fieldproject.backend.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FarmRepository extends JpaRepository<Farm, Long> {
    List<Farm> findByUser(User user);
    boolean existsByUserAndName(User user, String name);
}