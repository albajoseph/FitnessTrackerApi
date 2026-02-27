package fitnesstracker.repository;

import fitnesstracker.entity.FitnessRecord;
import org.springframework.data.repository.CrudRepository;
import java.util.List;

public interface FitnessRepository extends CrudRepository<FitnessRecord, Long> {
    // Sorts by ID descending to get the newest records first
    List<FitnessRecord> findAllByOrderByIdDesc();
}