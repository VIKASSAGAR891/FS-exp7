package com.example.experiment7.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    /**
     * GET /api/admin/dashboard
     * Accessible by ROLE_ADMIN only.
     * A ROLE_USER attempting this receives 403 Forbidden.
     */
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> adminDashboard(Authentication authentication) {
        return ResponseEntity.ok(Map.of(
                "message", "Welcome, admin! You have full access.",
                "username", authentication.getName(),
                "role", "ROLE_ADMIN",
                "stats", Map.of(
                        "totalUsers", 2,
                        "activeUsers", 2,
                        "adminUsers", 1
                )
        ));
    }

    /**
     * GET /api/admin/users
     * Returns all registered users (simulated list).
     * Accessible by ROLE_ADMIN only.
     */
    @GetMapping("/users")
    public ResponseEntity<Map<String, Object>> listUsers() {
        List<Map<String, String>> users = List.of(
                Map.of("username", "user1", "role", "ROLE_USER", "status", "active"),
                Map.of("username", "admin1", "role", "ROLE_ADMIN", "status", "active")
        );
        return ResponseEntity.ok(Map.of(
                "message", "Admin: list of all users",
                "users", users
        ));
    }
}
