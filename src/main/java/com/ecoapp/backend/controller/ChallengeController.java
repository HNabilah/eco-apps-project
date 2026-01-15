package com.ecoapp.backend.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecoapp.backend.dto.ContributionDTO;
import com.ecoapp.backend.entity.Challenge;
import com.ecoapp.backend.entity.ChallengeHistory;
import com.ecoapp.backend.service.ChallengeHistoryService;
import com.ecoapp.backend.service.ChallengeService;
import com.ecoapp.backend.util.JwtUtil;

@RestController
@RequestMapping("/api/challenges")
public class ChallengeController {

    private final ChallengeService challengeService;
    private final ChallengeHistoryService challengeHistoryService;
    private final JwtUtil jwtUtil;

    public ChallengeController(ChallengeService challengeService,
            ChallengeHistoryService challengeHistoryService, JwtUtil jwtUtil) {
        this.challengeService = challengeService;
        this.challengeHistoryService = challengeHistoryService;
        this.jwtUtil = jwtUtil;
    }

    // ----------------- Challenge Endpoints -----------------
    // --- Create a challenge (requires authorization) ---
    @PostMapping
    public ResponseEntity<Map<String, Object>> createChallenge(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("challengeType") String challengeType, // "daily" or "community"
            @RequestParam("communityId") Integer communityId,
            @RequestParam("points") Integer points,
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate,
            @RequestParam("target") Integer target,
            @RequestParam(value = "challengeMode", defaultValue = "binary") String challengeMode // "binary" or "numeric"
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(
                challengeService.createChallenge(
                        title, description, challengeType,
                        startDate != null ? LocalDateTime.parse(startDate) : null,
                        endDate != null ? LocalDateTime.parse(endDate) : null,
                        communityId, userId,
                        points, target, challengeMode
                )
        );
    }

    // --- Update a challenge (requires authorization) ---
    @PutMapping("/{challengeId}")
    public ResponseEntity<Map<String, Object>> updateChallenge(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable("challengeId") Integer challengeId,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "challengeType", required = false) String challengeType,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "points", required = false) Integer points,
            @RequestParam(value = "startDate", required = false) String startDate,
            @RequestParam(value = "endDate", required = false) String endDate,
            @RequestParam(value = "target", required = false) Integer target,
            @RequestParam(value = "challengeMode", required = false) String challengeMode
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(
                challengeService.updateChallenge(
                        challengeId, title, description, challengeType,
                        startDate != null ? LocalDateTime.parse(startDate) : null,
                        endDate != null ? LocalDateTime.parse(endDate) : null,
                        status, points, target, challengeMode
                )
        );
    }

    // --- Delete a challenge (requires authorization) ---
    @DeleteMapping("/{challengeId}")
    public ResponseEntity<Map<String, Object>> deleteChallenge(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable("challengeId") Integer challengeId
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(challengeService.deleteChallenge(challengeId));
    }

    // --- Get a challenge by ID (public) ---
    @GetMapping("/{challengeId}")
    public ResponseEntity<Optional<Challenge>> getChallengeById(@PathVariable("challengeId") Integer challengeId) {
        return ResponseEntity.ok(challengeService.getById(challengeId));
    }

    // --- Search challenges (public) ---
    @GetMapping("/search")
    public ResponseEntity<List<Challenge>> searchChallenges(
            @RequestParam("keyword") String keyword,
            @RequestParam("communityId") Integer communityId
    ) {
        return ResponseEntity.ok(challengeService.searchChallengesByTitle(keyword, communityId));
    }

    // --- Get latest challenges for a community (public) ---
    @GetMapping("/community/{communityId}/latest")
    public ResponseEntity<List<Challenge>> getLatestChallenges(
            @PathVariable("communityId") Integer communityId,
            @RequestParam(value = "limit", defaultValue = "5") int limit
    ) {
        return ResponseEntity.ok(challengeService.getLatestChallenges(communityId, limit));
    }

    // --- Get recommended challenges for a user in a community (requires authorization) ---
    @GetMapping("/community/{communityId}/recommended")
    public ResponseEntity<List<Challenge>> getRecommendedChallenges(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable("communityId") Integer communityId,
            @RequestParam(value = "limit", defaultValue = "5") int limit
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(challengeService.getRecommendedChallenges(userId, communityId, limit));
    }

    // --- Get popular challenges for a community (public) ---
    @GetMapping("/community/{communityId}/popular")
    public ResponseEntity<List<Challenge>> getPopularChallenges(
            @PathVariable("communityId") Integer communityId,
            @RequestParam(value = "topN", defaultValue = "5") int topN
    ) {
        return ResponseEntity.ok(challengeService.getPopularChallenges(communityId, topN));
    }

    // --- Get contribution chart for a challenge (public) ---
    @GetMapping("/{challengeId}/contributions")
    public ResponseEntity<List<ContributionDTO>> getChallengeContributionChart(
            @PathVariable("challengeId") Integer challengeId
    ) {
        return ResponseEntity.ok(challengeService.getChallengeContributionChart(challengeId));
    }

    // ----------------- Challenge History Endpoints -----------------
    // --- Get user joined challenges for a community (requires authorization) ---
    @GetMapping("/community/{communityId}/users/me/challenges")
    public ResponseEntity<List<ChallengeHistory>> getUserChallengesByCommunity(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable("communityId") Integer communityId
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(challengeHistoryService.getUserChallengeHistoryByCommunity(userId, communityId));
    }

    // --- Get a challenge history by ID (requires authorization) ---
    @GetMapping("/history/{historyId}")
    public ResponseEntity<Optional<ChallengeHistory>> getChallengeHistoryById(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable("historyId") Long historyId
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(challengeHistoryService.getById(historyId));
    }

    // --- Join a challenge (requires authorization) ---
    @PostMapping("/{challengeId}/members")
    public ResponseEntity<Map<String, Object>> joinChallenge(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable("challengeId") Integer challengeId
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(challengeHistoryService.joinChallenge(userId, challengeId));
    }

    // --- Leave a challenge (requires authorization) ---
    @DeleteMapping("/{challengeId}/members/{historyId}")
    public ResponseEntity<Map<String, Object>> leaveChallenge(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable("challengeId") Integer challengeId,
            @PathVariable("historyId") Long historyId
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(challengeHistoryService.leaveChallenge(historyId));
    }

    // --- Update challenge progress (requires authorization) ---
    @PatchMapping("/{challengeId}/members/{historyId}/progress")
    public ResponseEntity<Map<String, Object>> updateProgress(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable("challengeId") Integer challengeId,
            @PathVariable("historyId") Long historyId,
            @RequestParam("progress") Integer progress
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(challengeHistoryService.updateProgress(historyId, progress));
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
