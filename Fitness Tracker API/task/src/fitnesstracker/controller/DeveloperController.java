package fitnesstracker.controller;

import fitnesstracker.entity.Developer;
import fitnesstracker.repository.DeveloperRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/developers")
public class DeveloperController {
    private final DeveloperRepository repository;
    private final PasswordEncoder encoder;

    public DeveloperController(DeveloperRepository repository, PasswordEncoder encoder) {
        this.repository = repository;
        this.encoder = encoder;
    }

    @PostMapping("/signup")
    public ResponseEntity<Void> signup(@Valid @RequestBody Developer dev) {
        if (repository.existsByEmailIgnoreCase(dev.getEmail())) {
            return ResponseEntity.badRequest().build();
        }

        dev.setPassword(encoder.encode(dev.getPassword()));
        Developer saved = repository.save(dev);

        return ResponseEntity.created(URI.create("/api/developers/" + saved.getId())).build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getDeveloper(@PathVariable Long id, @AuthenticationPrincipal UserDetails details) {
        Developer dev = repository.findById(id).orElse(null);

        if (dev == null || !dev.getEmail().equalsIgnoreCase(details.getUsername())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        // Updated stream to include the "category" field in the response
        List<Map<String, Object>> applications = dev.getApplications().stream()
                .map(app -> Map.<String, Object>of(
                        "id", app.getId(),
                        "name", app.getName(),
                        "description", app.getDescription(),
                        "apikey", app.getApikey(),
                        "category", app.getCategory() // Added for Stage 5
                ))
                .toList();

        return ResponseEntity.ok(Map.of(
                "id", dev.getId(),
                "email", dev.getEmail(),
                "applications", applications
        ));
    }
}