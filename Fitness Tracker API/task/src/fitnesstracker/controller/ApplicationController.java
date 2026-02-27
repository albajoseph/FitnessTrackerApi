package fitnesstracker.controller;

import fitnesstracker.entity.Application;
import fitnesstracker.entity.Developer;
import fitnesstracker.repository.ApplicationRepository;
import fitnesstracker.repository.DeveloperRepository;
import fitnesstracker.util.KeyGenerator;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {
    private final ApplicationRepository appRepo;
    private final DeveloperRepository devRepo;

    public ApplicationController(ApplicationRepository appRepo, DeveloperRepository devRepo) {
        this.appRepo = appRepo;
        this.devRepo = devRepo;
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerApp(@Valid @RequestBody Application app,
                                         @AuthenticationPrincipal UserDetails details) {
        // Check if application name is unique
        if (appRepo.existsByName(app.getName())) {
            return ResponseEntity.badRequest().build();
        }

        // Fetch the developer currently authenticated via Basic Auth
        Developer dev = devRepo.findByEmailIgnoreCase(details.getUsername()).orElseThrow();

        // Link the app to the developer and generate the unique API key
        app.setDeveloper(dev);
        app.setApikey(KeyGenerator.generateKey());

        // Save the application (including the category field from the request body)
        Application saved = appRepo.save(app);

        // Return 201 CREATED with the required JSON body
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "name", saved.getName(),
                "apikey", saved.getApikey(),
                "category", saved.getCategory() // Added for Stage 5
        ));
    }
}