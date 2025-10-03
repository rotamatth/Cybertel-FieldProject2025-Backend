package cybertel.fieldproject.backend.repositories;

import cybertel.fieldproject.backend.entities.FarmEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FarmRepository extends JpaRepository<FarmEntity, Long> {

    List<FarmEntity> findByOwnerUsername(String username);

    Optional<FarmEntity> findByIdAndOwnerUsername(Long id, String username);
}
