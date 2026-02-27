package fitnesstracker.config;

import fitnesstracker.entity.Application;
import fitnesstracker.repository.ApplicationRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ApiKeyFilter extends OncePerRequestFilter {
    private final ApplicationRepository repository;

    // Thread-safe map to store the last request timestamp for each API key
    private static final Map<String, Long> lastRequestTimeMap = new ConcurrentHashMap<>();

    public ApiKeyFilter(ApplicationRepository repository) {
        this.repository = repository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        String apiKey = request.getHeader("X-API-Key");

        // Only apply API Key logic to tracker endpoints
        if (path.startsWith("/api/tracker")) {
            if (apiKey != null) {
                Application app = repository.findByApikey(apiKey).orElse(null);

                if (app != null) {
                    // Check Rate Limit for basic applications
                    if ("basic".equalsIgnoreCase(app.getCategory())) {
                        if (!tryConsumeToken(apiKey)) {
                            response.setStatus(429); // 429 TOO MANY REQUESTS
                            return; // Stop the filter chain
                        }
                    }

                    // Authenticate the request
                    var auth = new UsernamePasswordAuthenticationToken(
                            app, null, List.of(new SimpleGrantedAuthority("ROLE_APP")));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    private boolean tryConsumeToken(String apiKey) {
        long currentTime = System.currentTimeMillis();
        long lastTime = lastRequestTimeMap.getOrDefault(apiKey, 0L);

        // 1 request per second means at least 1000ms must have passed
        if (currentTime - lastTime >= 1000) {
            lastRequestTimeMap.put(apiKey, currentTime);
            return true;
        }
        return false;
    }
}