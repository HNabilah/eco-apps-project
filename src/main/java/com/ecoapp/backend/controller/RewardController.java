package com.ecoapp.backend.controller;

import com.ecoapp.backend.entity.RedeemedReward;
import com.ecoapp.backend.entity.Reward;
import com.ecoapp.backend.service.RewardService;
import com.ecoapp.backend.service.RedeemedRewardService;
import com.ecoapp.backend.util.JwtUtil;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rewards")
public class RewardController {

    private final RewardService rewardService;
    private final RedeemedRewardService redeemedRewardService;
    private final JwtUtil jwtUtil;

    public RewardController(RewardService rewardService, RedeemedRewardService redeemedRewardService, JwtUtil jwtUtil) {
        this.rewardService = rewardService;
        this.redeemedRewardService = redeemedRewardService;
        this.jwtUtil = jwtUtil;
    }

    // ----------------- Reward Endpoints -----------------

    // --- Create a reward (admin-level) (requires authorization) ---
    @PostMapping
    public ResponseEntity<Map<String, Object>> createReward(
            @RequestParam("name") String name,
            @RequestParam("description") String description,
            @RequestParam("pointsRequired") Integer pointsRequired,
            @RequestParam("quantityProvided") Integer quantityProvided,
            @RequestHeader("Authorization") String authHeader
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) return unauthorizedResponse();

        return ResponseEntity.ok(rewardService.createReward(name, description, pointsRequired, quantityProvided, userId));
    }

    // --- Get a reward by Id (public) ---
    @GetMapping("/{rewardId}")
    public ResponseEntity<Reward> getRewardById(@PathVariable("rewardId") Integer rewardId) {
        return rewardService.getById(rewardId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // --- Get all rewards (public) ---
    @GetMapping
    public ResponseEntity<List<Reward>> getAllRewards() {
        return ResponseEntity.ok(rewardService.getAll());
    }

    // --- Update a reward (admin-level) (requires authorization) ---
    @PutMapping("/{rewardId}")
    public ResponseEntity<Map<String, Object>> updateReward(
            @PathVariable Integer rewardId,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "pointsRequired", required = false) Integer pointsRequired,
            @RequestParam(value = "quantityProvided", required = false) Integer quantityProvided,
            @RequestParam(value = "isActive", required = false) Boolean isActive,
            @RequestHeader("Authorization") String authHeader
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) return unauthorizedResponse();

        Map<String, Object> response = rewardService.updateReward(rewardId, name, description, pointsRequired, quantityProvided, isActive);
        return (Boolean) response.get("success") ? ResponseEntity.ok(response) : ResponseEntity.badRequest().body(response);
    }

    // --- Delete a reward (admin-level) (requires authorization) ---
    @DeleteMapping("/{rewardId}")
    public ResponseEntity<Map<String, Object>> deleteReward(
            @PathVariable("rewardId") Integer rewardId,
            @RequestHeader("Authorization") String authHeader
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) return unauthorizedResponse();

        Map<String, Object> response = rewardService.deleteReward(rewardId);
        return (Boolean) response.get("success") ? ResponseEntity.ok(response) : ResponseEntity.badRequest().body(response);
    }

    // ----------------- Redeemed Reward Endpoints -----------------

    // --- Redeem a reward (current user) (requires authorization) ---
    @PostMapping("/{rewardId}/redeem")
    public ResponseEntity<Map<String, Object>> redeemReward(
            @PathVariable("rewardId") Integer rewardId,
            @RequestHeader("Authorization") String authHeader
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) return unauthorizedResponse();

        Map<String, Object> response = redeemedRewardService.redeemReward(userId, rewardId);
        return (Boolean) response.get("success") ? ResponseEntity.ok(response) : ResponseEntity.badRequest().body(response);
    }

    // --- Get redeemed rewards for current user (requires authorization) ---
    @GetMapping("/me/redeemed")
    public ResponseEntity<List<RedeemedReward>> getMyRedeemedRewards(
            @RequestHeader("Authorization") String authHeader
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) return unauthorizedResponse();

        return ResponseEntity.ok(redeemedRewardService.getAllRedeemedRewardsForUser(userId));
    }

    // --- Get a redeemed reward by Id (public) ---
    @GetMapping("/redeemed/{redeemedRewardId}")
    public ResponseEntity<RedeemedReward> getRedeemedRewardById(@PathVariable("redeemedRewardId") Long redeemedRewardId) {
        return redeemedRewardService.getById(redeemedRewardId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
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
