package com.ecoapp.backend.controller;

import com.ecoapp.backend.entity.Preference;
import com.ecoapp.backend.service.PreferenceService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.ecoapp.backend.util.JwtUtil;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users/{userId}/preferences")
public class PreferenceController {

    private final PreferenceService preferenceService;
    private final JwtUtil jwtUtil; 

    public PreferenceController(PreferenceService preferenceService, JwtUtil jwtUtil) {
        this.preferenceService = preferenceService;
        this.jwtUtil = jwtUtil;
    }

    // ----------------- Preference Endpoints -----------------

    // --- Create a preference (requires authorization) ---
    @PostMapping
    public ResponseEntity<Map<String, Object>> createPreference(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestParam("category") String category
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(preferenceService.createPreference(category, userId));
    }

    // --- Delete a preference (requires authorization) ---
    @DeleteMapping("/{preferenceId}")
    public ResponseEntity<Map<String, Object>> deletePreference(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable("preferenceId") Long preferenceId
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(preferenceService.deletePreference(preferenceId));
    }

    // --- Get a preference by ID (requires authorization) ---
    @GetMapping("/{preferenceId}")
    public ResponseEntity<Preference> getPreferenceById(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable("preferenceId") Long preferenceId
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return preferenceService.getById(preferenceId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // --- Get all preferences for a user (requires authorization) ---
    @GetMapping
    public ResponseEntity<List<Preference>> getPreferencesForUser(
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }
        return ResponseEntity.ok(preferenceService.getAllPreferencesForUser(userId));
    }

    // ----------------- Helper Methods -----------------
    private Integer validateTokenOrReturnUnauthorized(String authHeader) {
        try {
            String token = authHeader.replace("Bearer ", "");
            return jwtUtil.getUserIdFromToken(token);
        } catch (Exception e) {
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private <T> ResponseEntity<T> unauthorizedResponse() {
        return (ResponseEntity<T>) ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                Map.of(
                        "success", false,
                        "message", "Invalid or expired token"
                )
        );
    }
}
