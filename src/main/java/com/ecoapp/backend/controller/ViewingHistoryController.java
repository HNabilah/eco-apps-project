package com.ecoapp.backend.controller;

import com.ecoapp.backend.entity.GlobalNews;
import com.ecoapp.backend.entity.LearningMaterial;
import com.ecoapp.backend.service.ViewingHistoryService;
import com.ecoapp.backend.util.JwtUtil;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users/{userId}/viewing-history")
public class ViewingHistoryController {

    private final ViewingHistoryService viewingHistoryService;
    private final JwtUtil jwtUtil;

    public ViewingHistoryController(ViewingHistoryService viewingHistoryService, JwtUtil jwtUtil) {
        this.viewingHistoryService = viewingHistoryService;
        this.jwtUtil = jwtUtil;
    }

    // ----------------- Viewing History Endpoints -----------------
    // --- Record a viewing (requires authorization) ---
    @PostMapping("/items")
    public ResponseEntity<Map<String, Object>> recordViewing(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestParam("itemType") String itemType, // "learning_material" or "global_news"
            @RequestParam("itemId") Number itemId
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(
                viewingHistoryService.recordViewing(itemType, itemId, userId)
        );
    }

    // --- Get a viewing history record with item details (requires authorization) ---
    @GetMapping("/{historyId}")
    public ResponseEntity<Map<String, Object>> getViewingHistoryWithItem(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable("historyId") Long historyId
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(
                viewingHistoryService.getViewingHistoryWithItem(historyId)
        );
    }

    // --- Get all viewed learning materials (requires authorization) ---
    @GetMapping("/learning-materials")
    public ResponseEntity<List<LearningMaterial>> getViewedLearningMaterials(
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(
                viewingHistoryService.searchViewedLearningMaterials(userId, "")
        );
    }

    // --- Search viewed learning materials (requires authorization) ---
    @GetMapping("/learning-materials/search")
    public ResponseEntity<List<LearningMaterial>> searchViewedLearningMaterials(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestParam(value = "keyword", required = false) String keyword
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(
                viewingHistoryService.searchViewedLearningMaterials(userId, keyword)
        );
    }

    // --- Get all viewed global news (requires authorization) ---
    @GetMapping("/global-news")
    public ResponseEntity<List<GlobalNews>> getViewedGlobalNews(
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(
                viewingHistoryService.searchViewedGlobalNews(userId, "")
        );
    }

    // --- Search viewed global news (requires authorization) ---
    @GetMapping("/global-news/search")
    public ResponseEntity<List<GlobalNews>> searchViewedGlobalNews(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestParam(value = "keyword", required = false) String keyword
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(
                viewingHistoryService.searchViewedGlobalNews(userId, keyword)
        );
    }

    // --- Combined search (requires authorization) ---
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchViewingHistory(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestParam(value = "keyword", required = false) String keyword
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(
                viewingHistoryService.searchViewingHistory(userId, keyword)
        );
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
