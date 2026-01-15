package com.ecoapp.backend.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ecoapp.backend.entity.GlobalNews;
import com.ecoapp.backend.service.GlobalNewsService;
import com.ecoapp.backend.util.JwtUtil;

@RestController
@RequestMapping("/api/news")
public class GlobalNewsController {

    private final GlobalNewsService globalNewsService;
    private final JwtUtil jwtUtil;

    public GlobalNewsController(GlobalNewsService globalNewsService, JwtUtil jwtUtil) {
        this.globalNewsService = globalNewsService;
        this.jwtUtil = jwtUtil;
    }

    // ----------------- Global News Endpoints -----------------

    // --- Create a news (requires authorization) ---
    @PostMapping
    public ResponseEntity<Map<String, Object>> createNews(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam("title") String title,
            @RequestParam("source") String source,
            @RequestParam("contentUrl") String contentUrl,
            @RequestParam("category") String category,
            @RequestParam("publishedAt") LocalDateTime publishedAt,
            @RequestParam("communityId") Integer communityId
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) return unauthorizedResponse();

        return ResponseEntity.ok(
                globalNewsService.saveNews(title, source, contentUrl, category, publishedAt, communityId)
        );
    }

    // --- Get news by ID (public) ---
    @GetMapping("/{newsId}")
    public ResponseEntity<GlobalNews> getNewsById(
            @PathVariable("newsId") Long newsId,
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        Integer userId = null;
        if (authHeader != null) {
            try {
                userId = jwtUtil.getUserIdFromToken(authHeader.replace("Bearer ", ""));
            } catch (Exception ignored) {}
        }

        return globalNewsService.getNewsById(newsId, userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<GlobalNews>> getAllNews() {
        return ResponseEntity.ok(globalNewsService.getAllNews());
    }

    // --- Search news by keyword (public) ---
    @GetMapping("/search")
    public ResponseEntity<List<GlobalNews>> searchNews(@RequestParam("keyword") String keyword) {
        return ResponseEntity.ok(globalNewsService.findNewsByKeyword(keyword));
    }


    // --- Get latest news (public) ---
    @GetMapping("/latest")
    public ResponseEntity<List<GlobalNews>> getLatestNews(
            @RequestParam("communityId") Integer communityId,
            @RequestParam(value = "limit", defaultValue = "10") int limit
    ) {
        return ResponseEntity.ok(globalNewsService.getLatestNews(communityId, limit));
    }

    // --- Get recommended news for current user (requires authorization) ---
    @GetMapping("/recommended/me")
    public ResponseEntity<List<GlobalNews>> getRecommendedNews(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam("communityId") Integer communityId,
            @RequestParam(value = "limit", defaultValue = "10") int limit
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) return unauthorizedResponse();

        return ResponseEntity.ok(globalNewsService.getRecommendedNews(userId, communityId, limit));
    }

    // --- Get popular news in recent days (public) ---
    @GetMapping("/popular")
    public ResponseEntity<List<GlobalNews>> getPopularNews(
            @RequestParam Integer communityId,
            @RequestParam(value = "limit", defaultValue = "10") int limit,
            @RequestParam(value = "daysBack", defaultValue = "7") int daysBack
    ) {
        return ResponseEntity.ok(globalNewsService.getPopularNews(communityId, limit, daysBack));
    }

    // --- Import/fetch news from external API (public/admin) ---
    @PostMapping("/import")
    public ResponseEntity<Map<String, Object>> importNews(
            @RequestParam("apiUrl") String apiUrl,
            @RequestParam("communityId") Integer communityId
    ) {
        globalNewsService.fetchAndSaveNewsFromApi(apiUrl, communityId);

        return ResponseEntity.ok(
                Map.of(
                        "success", true,
                        "message", "News fetched and stored successfully"
                )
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
    @PostMapping("/{newsId}/view")
    public ResponseEntity<?> viewNews(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long newsId
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) return unauthorizedResponse();

        globalNewsService.recordNewsView(userId, newsId);
        return ResponseEntity.ok(Map.of("success", true));
    }

}
