package com.translink.api.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.translink.api.dto.ApiResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class LoginRateLimitFilter extends OncePerRequestFilter {

    private final ConcurrentHashMap<String, AtomicInteger> loginAttempts = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Long> blockExpiry = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper;

    private static final int MAX_ATTEMPTS = 5;
    private static final long BLOCK_DURATION_MS = 900_000; // 15 minutes

    public LoginRateLimitFilter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        if ("/api/v1/auth/login".equals(request.getRequestURI()) && "POST".equalsIgnoreCase(request.getMethod())) {
            String clientIp = getClientIp(request);

            Long expiry = blockExpiry.get(clientIp);
            if (expiry != null && System.currentTimeMillis() < expiry) {
                long remainingSeconds = (expiry - System.currentTimeMillis()) / 1000;
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                ApiResponse<?> err = ApiResponse.error("Too many login attempts. Try again in " + remainingSeconds + " seconds", "RATE_LIMITED");
                objectMapper.writeValue(response.getOutputStream(), err);
                return;
            }

            if (expiry != null && System.currentTimeMillis() >= expiry) {
                blockExpiry.remove(clientIp);
                loginAttempts.remove(clientIp);
            }

            AtomicInteger attempts = loginAttempts.computeIfAbsent(clientIp, k -> new AtomicInteger(0));
            int currentAttempts = attempts.incrementAndGet();

            if (currentAttempts > MAX_ATTEMPTS) {
                blockExpiry.put(clientIp, System.currentTimeMillis() + BLOCK_DURATION_MS);
                loginAttempts.remove(clientIp);

                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                ApiResponse<?> err = ApiResponse.error("Too many login attempts. Account blocked for 15 minutes", "RATE_LIMITED");
                objectMapper.writeValue(response.getOutputStream(), err);
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    public void recordSuccessfulLogin(String clientIp) {
        loginAttempts.remove(clientIp);
        blockExpiry.remove(clientIp);
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        return request.getRemoteAddr();
    }
}
