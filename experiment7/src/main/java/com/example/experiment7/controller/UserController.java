package com.example.experiment7.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class UserController {

    // ---------------------------------------------------------------
    // PUBLIC — no authentication required
    // ---------------------------------------------------------------

    /**
     * GET /api/public/hello
     * Accessible by everyone.
     */
    @GetMapping("/api/public/hello")
    public ResponseEntity<Map<String, String>> publicHello() {
        return ResponseEntity.ok(Map.of(
                "message", "This is a public endpoint — no authentication required."
        ));
    }

    // ---------------------------------------------------------------
    // USER — requires ROLE_USER or ROLE_ADMIN
    // ---------------------------------------------------------------

    /**
     * GET /api/user/profile
     * Returns the authenticated user's username and role.
     * Requires: ROLE_USER or ROLE_ADMIN
     */
    @GetMapping("/api/user/profile")
    public ResponseEntity<Map<String, String>> userProfile(Authentication authentication) {
        String role = authentication.getAuthorities().stream()
                .findFirst()
                .map(a -> a.getAuthority())
                .orElse("UNKNOWN");

        return ResponseEntity.ok(Map.of(
                "message", "Welcome, authenticated user!",
                "username", authentication.getName(),
                "role", role
        ));
    }
}
