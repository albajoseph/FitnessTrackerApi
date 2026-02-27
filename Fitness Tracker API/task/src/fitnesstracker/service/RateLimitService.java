package fitnesstracker.service;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimitService {
    // Stores the timestamp (ms) of the last successful request for each API key
    private final Map<String, Long> lastRequestMap = new ConcurrentHashMap<>();

    public boolean tryConsume(String apiKey, String category) {
        if ("premium".equalsIgnoreCase(category)) {
            return true; // No limits for premium
        }

        long currentTime = System.currentTimeMillis();
        // Since r = 1 req/sec, we need 1000ms between requests
        long minInterval = 1000;

        // computeIfAbsent or atomic update logic
        Long lastRequest = lastRequestMap.get(apiKey);

        if (lastRequest == null || (currentTime - lastRequest) >= minInterval) {
            lastRequestMap.put(apiKey, currentTime);
            return true;
        }

        return false;
    }
}