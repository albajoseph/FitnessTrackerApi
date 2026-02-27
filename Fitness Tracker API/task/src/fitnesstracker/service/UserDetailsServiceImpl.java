package fitnesstracker.service;

import fitnesstracker.entity.Developer;
import fitnesstracker.repository.DeveloperRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    private final DeveloperRepository repository;

    public UserDetailsServiceImpl(DeveloperRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Developer dev = repository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("Not found"));

        return User.withUsername(dev.getEmail())
                .password(dev.getPassword())
                .authorities("USER")
                .build();
    }
}