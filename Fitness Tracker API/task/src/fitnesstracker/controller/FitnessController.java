package fitnesstracker.controller;

import fitnesstracker.entity.Application;
import fitnesstracker.entity.FitnessRecord;
import fitnesstracker.repository.FitnessRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/tracker")
public class FitnessController {
    private final FitnessRepository repository;

    public FitnessController(FitnessRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void postRecord(@RequestBody FitnessRecord record, Authentication auth) {
        // Cast the principal back to our Application entity
        Application app = (Application) auth.getPrincipal();
        record.setApplication(app.getName());
        repository.save(record);
    }

    @GetMapping
    public List<FitnessRecord> getRecords() {
        return repository.findAllByOrderByIdDesc();
    }
}