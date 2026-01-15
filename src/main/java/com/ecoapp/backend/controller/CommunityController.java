package com.ecoapp.backend.controller;

import com.ecoapp.backend.entity.Community;
import com.ecoapp.backend.entity.User;
import com.ecoapp.backend.entity.ForumPost;
import com.ecoapp.backend.entity.Challenge;
import com.ecoapp.backend.service.CommunityService;
import com.ecoapp.backend.util.JwtUtil;
import com.ecoapp.backend.service.CommunityMemberService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/communities")
public class CommunityController {

    private final CommunityService communityService;
    private final CommunityMemberService communityMemberService;
    private final JwtUtil jwtUtil;

    public CommunityController(
            CommunityService communityService,
            CommunityMemberService communityMemberService,
            JwtUtil jwtUtil
    ) {
        this.communityService = communityService;
        this.communityMemberService = communityMemberService;
        this.jwtUtil = jwtUtil;
    }

    // ----------------- Community Endpoints -----------------
    // --- Create Community (requires authorization) ---
    @PostMapping
    public ResponseEntity<Map<String, Object>> createCommunity(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam("name") String name,
            @RequestParam("description") String description
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(communityService.createCommunity(name, description));
    }

    // --- Update Community (requires authorization) ---
    @PutMapping("/{communityId}")
    public ResponseEntity<Map<String, Object>> updateCommunity(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable(value = "communityId", required = false) Integer communityId,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "description", required = false) String description
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(communityService.updateCommunity(communityId, name, description));
    }

    // --- Get Community by ID (public) ---
    @GetMapping("/{communityId}")
    public ResponseEntity<Community> getCommunityById(@PathVariable("communityId") Integer communityId) {
        return communityService.getById(communityId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // --- Search Communities (public) ---
    @GetMapping("/search")
    public ResponseEntity<List<Community>> searchCommunities(@RequestParam("keyword") String keyword) {
        return ResponseEntity.ok(communityService.searchByName(keyword));
    }

    // --- Get All Communities (public) ---
    @GetMapping
    public ResponseEntity<List<Community>> getAllCommunities() {
        return ResponseEntity.ok(communityService.getAllCommunities());
    }

    // --- Delete Community (requires authorization) ---
    @DeleteMapping("/{communityId}")
    public ResponseEntity<Map<String, Object>> deleteCommunity(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable("communityId") Integer communityId
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(communityService.deleteCommunity(communityId));
    }

    // --- Get Members of a Community (public) ---
    @GetMapping("/{communityId}/members")
    public ResponseEntity<List<User>> getCommunityMembers(@PathVariable("communityId") Integer communityId) {
        return ResponseEntity.ok(communityService.getCommunityMembers(communityId));
    }

    // --- Get Forum Posts of a Community (public) ---
    @GetMapping("/{communityId}/forum-posts")
    public ResponseEntity<List<ForumPost>> getForumPosts(@PathVariable("communityId") Integer communityId) {
        return ResponseEntity.ok(communityService.getForumPosts(communityId));
    }

    // --- Get Active Challenges (public) ---
    @GetMapping("/{communityId}/challenges/active")
    public ResponseEntity<List<Challenge>> getActiveChallenges(@PathVariable("communityId") Integer communityId) {
        return ResponseEntity.ok(communityService.getActiveChallenges(communityId));
    }

    // --- Get Past Challenges (public) ---
    @GetMapping("/{communityId}/challenges/past")
    public ResponseEntity<List<Challenge>> getPastChallenges(@PathVariable("communityId") Integer communityId) {
        return ResponseEntity.ok(communityService.getPastChallenges(communityId));
    }

    // ----------------- Community Member Endpoints -----------------
    // --- Get communities joined by a user (requires authorization) ---
    @GetMapping("/users/me/communities")
    public ResponseEntity<List<Community>> getUserJoinedCommunities(
            @RequestHeader("Authorization") String authHeader
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(communityMemberService.getUserJoinedCommunities(userId));
    }

    // --- Join a Community (requires authorization) ---
    @PostMapping("/{communityId}/members")
    public ResponseEntity<Map<String, Object>> joinCommunity(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable("communityId") Integer communityId
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(communityMemberService.joinCommunity(userId, communityId));
    }

    // --- Leave a Community (requires authorization) ---
    @DeleteMapping("/{communityId}/members/me")
    public ResponseEntity<Map<String, Object>> leaveCommunity(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable("communityId") Integer communityId
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(communityMemberService.leaveCommunity(userId, communityId));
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
