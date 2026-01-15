package com.ecoapp.backend.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ecoapp.backend.entity.LearningMaterial;
import com.ecoapp.backend.service.LearningMaterialService;
import com.ecoapp.backend.service.ViewingHistoryService;
import com.ecoapp.backend.util.JwtUtil;

@RestController
@RequestMapping("/api/materials")
public class LearningMaterialController {

    private final LearningMaterialService learningMaterialService;
    private final ViewingHistoryService viewingHistoryService;
    private final JwtUtil jwtUtil;

    public LearningMaterialController(LearningMaterialService learningMaterialService, ViewingHistoryService viewingHistoryService, JwtUtil jwtUtil) {
        this.learningMaterialService = learningMaterialService;
        this.viewingHistoryService=viewingHistoryService;
        this.jwtUtil = jwtUtil;
    }

    // ----------------- Learning Material Endpoints -----------------
    // --- Create a learning material (requires authorization) ---
    @PostMapping
    public ResponseEntity<Map<String, Object>> createMaterial(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam("title") String title,
            @RequestParam("type") String type,
            @RequestParam("contentUrl") String contentUrl,
            @RequestParam("category") String category,
            @RequestParam("communityId") Integer communityId
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(
                learningMaterialService.createMaterial(title, type, contentUrl, category, userId, communityId)
        );
    }


    // --- Update a learning material (requires authorization) ---
    @PutMapping("/{materialId}")
    public ResponseEntity<Map<String, Object>> updateMaterial(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable("materialId") Integer materialId,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "contentUrl", required = false) String contentUrl,
            @RequestParam(value = "category", required = false) String category
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(
                learningMaterialService.updateMaterial(materialId, title, type, contentUrl, category)
        );
    }

    // --- Delete a learning material (requires authorization) ---
    @DeleteMapping("/{materialId}")
    public ResponseEntity<Map<String, Object>> deleteMaterial(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable("materialId") Integer materialId
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(
                learningMaterialService.deleteMaterial(materialId)
        );
    }

    // --- Search materials by keyword (public) ---
    @GetMapping("/search")
    public ResponseEntity<List<LearningMaterial>> searchMaterials(@RequestParam("keyword") String keyword) {
        return ResponseEntity.ok(
                learningMaterialService.findMaterialsByKeyword(keyword)
        );
    }

    // --- Get latest materials for a community (public) ---
    @GetMapping("/latest")
    public ResponseEntity<List<LearningMaterial>> getLatestMaterials(
            @RequestParam("communityId") Integer communityId,
            @RequestParam(value = "limit", defaultValue = "10") int limit
    ) {
        return ResponseEntity.ok(
                learningMaterialService.getLatestMaterials(communityId, limit)
        );
    }

    // --- Get recommended materials for a user in a community (requires authorization) ---
    @GetMapping("/recommended")
    public ResponseEntity<List<LearningMaterial>> getRecommendedMaterials(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam("communityId") Integer communityId,
            @RequestParam(value = "limit", defaultValue = "10") int limit
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(
                learningMaterialService.getRecommendedMaterials(userId, communityId, limit)
        );
    }

    // --- Get popular materials in a community (public) ---
    @GetMapping("/popular")
    public ResponseEntity<List<LearningMaterial>> getPopularMaterials(
            @RequestParam("communityId") Integer communityId,
            @RequestParam(value = "topN", defaultValue = "10") int topN
    ) {
        return ResponseEntity.ok(
                learningMaterialService.getPopularMaterials(communityId, topN)
        );
    }

    // --- Get today's recommended material for a user in a community (requires authorization) ---
    @GetMapping("/users/me/today")
    public ResponseEntity<LearningMaterial> getTodaysRecommendation(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam("communityId") Integer communityId
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(learningMaterialService.getTodaysRecommendation(communityId, userId));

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
    @GetMapping("/{materialId}")
    public ResponseEntity<LearningMaterial> getMaterial(
            @PathVariable Long materialId,
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        Integer userId = null;

        // Extract user ID from JWT if header is provided
        if (authHeader != null) {
            try {
                userId = jwtUtil.getUserIdFromToken(authHeader.replace("Bearer ", ""));
            } catch (Exception ignored) {
            }
        }

        // Record viewing history only if user is logged in
        viewingHistoryService.saveView(userId, "MATERIAL", materialId);

        // Fetch material from service
        LearningMaterial material = learningMaterialService.getMaterialById(materialId.intValue())
                .orElseThrow(() -> new RuntimeException("Material not found"));

        return ResponseEntity.ok(material);
    }



}
