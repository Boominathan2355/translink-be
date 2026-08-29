package com.translink.api.controller;

import com.translink.api.dto.ApiResponse;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
public class HealthController {

    @GetMapping("/")
    public ResponseEntity<String> root() {
        String html = """
            <!DOCTYPE html>
            <html>
            <head><title>Translink Fleet API</title><meta charset="utf-8"/></head>
            <body style="font-family:system-ui,-apple-system,sans-serif;padding:40px;background:#0b0f19;color:#f3f4f6;">
              <h1 style="color:#60a5fa;">Translink Fleet Management System — Backend API</h1>
              <p>Spring Boot 3.3.3 + Java 21 REST API server is up and running on port 4000.</p>
              <ul>
                <li>Health check: <a style="color:#38bdf8;" href="/health">/health</a></li>
                <li>API Manifest: <a style="color:#38bdf8;" href="/api">/api</a></li>
                <li>H2 Console: <a style="color:#38bdf8;" href="/h2-console">/h2-console</a></li>
              </ul>
            </body>
            </html>
            """;
        return ResponseEntity.ok().contentType(MediaType.TEXT_HTML).body(html);
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
            "status", "ok",
            "timestamp", Instant.now().toString(),
            "service", "translink-be",
            "version", "0.1.0"
        ));
    }

    @GetMapping("/api")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> apiManifest() {
        List<Map<String, Object>> modules = List.of(
            Map.of("name", "Auth", "status", "implemented", "base", "/api/v1/auth"),
            Map.of("name", "Users", "status", "implemented", "base", "/api/v1/users"),
            Map.of("name", "Roles", "status", "implemented", "base", "/api/v1/roles"),
            Map.of("name", "Owners", "status", "implemented", "base", "/api/v1/owners"),
            Map.of("name", "Drivers", "status", "implemented", "base", "/api/v1/drivers"),
            Map.of("name", "Vehicles", "status", "implemented", "base", "/api/v1/vehicles"),
            Map.of("name", "Trips", "status", "implemented", "base", "/api/v1/trips"),
            Map.of("name", "Expenses", "status", "implemented", "base", "/api/v1/expenses"),
            Map.of("name", "Wallet", "status", "implemented", "base", "/api/v1/wallet"),
            Map.of("name", "Approvals", "status", "implemented", "base", "/api/v1/approvals"),
            Map.of("name", "Notifications", "status", "implemented", "base", "/api/v1/notifications"),
            Map.of("name", "Reports", "status", "implemented", "base", "/api/v1/reports"),
            Map.of("name", "Audit", "status", "implemented", "base", "/api/v1/audit-logs")
        );
        return ResponseEntity.ok(ApiResponse.ok(modules));
    }
}
