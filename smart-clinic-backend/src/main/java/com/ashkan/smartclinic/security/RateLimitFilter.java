package com.ashkan.smartclinic.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/** A bounded, per-process fixed-window limiter. Use a shared store (e.g. Redis) in multi-instance deployments. */
@Component
public class RateLimitFilter extends OncePerRequestFilter {
    private record Window(long startedAt, AtomicInteger count) {}
    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper;
    private final int generalLimit;
    private final int loginLimit;
    private final long windowMillis;

    public RateLimitFilter(ObjectMapper objectMapper,
            @Value("${security.rate-limit.general-per-minute:120}") int generalLimit,
            @Value("${security.rate-limit.login-per-minute:10}") int loginLimit,
            @Value("${security.rate-limit.window-seconds:60}") long windowSeconds) {
        this.objectMapper = objectMapper;
        this.generalLimit = Math.max(1, generalLimit);
        this.loginLimit = Math.max(1, loginLimit);
        this.windowMillis = Math.max(1, windowSeconds) * 1000L;
    }

    @Override protected boolean shouldNotFilter(HttpServletRequest request) {
        return "OPTIONS".equalsIgnoreCase(request.getMethod())
                || request.getRequestURI().startsWith("/actuator/health");
    }

    @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                               FilterChain chain) throws ServletException, IOException {
        long now = System.currentTimeMillis();
        String route = request.getRequestURI().equals("/api/auth/login") ? "login" : "general";
        int limit = route.equals("login") ? loginLimit : generalLimit;
        String key = route + ":" + request.getRemoteAddr();
        Window current = windows.compute(key, (ignored, existing) -> {
            if (existing == null || now - existing.startedAt() >= windowMillis) {
                return new Window(now, new AtomicInteger(1));
            }
            existing.count().incrementAndGet();
            return existing;
        });
        // Periodic opportunistic cleanup prevents unbounded growth from changing client IPs.
        if (windows.size() > 10_000) {
            windows.entrySet().removeIf(entry -> now - entry.getValue().startedAt() >= windowMillis * 2);
        }
        int used = current.count().get();
        response.setHeader("X-RateLimit-Limit", String.valueOf(limit));
        response.setHeader("X-RateLimit-Remaining", String.valueOf(Math.max(0, limit - used)));
        if (used > limit) {
            long retryAfter = Math.max(1, (current.startedAt() + windowMillis - now + 999) / 1000);
            response.setStatus(429);
            response.setHeader("Retry-After", String.valueOf(retryAfter));
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            objectMapper.writeValue(response.getOutputStream(),
                    java.util.Map.of("timestamp", Instant.now().toString(), "status", 429,
                            "error", "Too Many Requests", "message", "Request limit exceeded. Please retry later."));
            return;
        }
        chain.doFilter(request, response);
    }
}
