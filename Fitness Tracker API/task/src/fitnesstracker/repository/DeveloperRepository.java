package fitnesstracker.repository;

import fitnesstracker.entity.Developer;
import org.springframework.data.repository.CrudRepository;
import java.util.Optional;

public interface DeveloperRepository extends CrudRepository<Developer, Long> {
    Optional<Developer> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
}