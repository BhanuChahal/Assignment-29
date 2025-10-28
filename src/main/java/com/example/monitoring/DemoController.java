package com.example.monitoring;

import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@RestController
public class DemoController {

    private final ExecutorService pool = Executors.newCachedThreadPool();

    @GetMapping("/")
    public Map<String, Object> home() {
        return Map.of("message", "Monitoring demo is running", "time", Instant.now().toString());
    }

    @GetMapping("/api/users")
    public List<Map<String, Object>> users() {
        return List.of(
                Map.of("id", 1, "name", "Alice"),
                Map.of("id", 2, "name", "Bob")
        );
    }

    /**
     * Stress the CPU for the specified number of seconds to help trigger alerts.
     * Example: GET /stress?seconds=30&threads=4
     */
    @GetMapping("/stress")
    public Map<String, Object> stress(@RequestParam(defaultValue = "20") int seconds,
                                      @RequestParam(defaultValue = "2") int threads) {
        for (int i = 0; i < threads; i++) {
            pool.submit(() -> busyWait(seconds));
        }
        return Map.of("status", "started", "seconds", seconds, "threads", threads, "at", Instant.now().toString());
    }

    private void busyWait(int seconds) {
        long end = System.nanoTime() + TimeUnit.SECONDS.toNanos(seconds);
        long x = 0;
        while (System.nanoTime() < end) {
            x += Math.sqrt(12345.6789); // some cpu work
        }
    }
}
