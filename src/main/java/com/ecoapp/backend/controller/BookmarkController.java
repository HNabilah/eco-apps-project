package com.ecoapp.backend.controller;

import com.ecoapp.backend.entity.Bookmark;
import com.ecoapp.backend.service.BookmarkService;
import com.ecoapp.backend.util.JwtUtil;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/bookmarks")
public class BookmarkController {

    private final BookmarkService bookmarkService;
    private final JwtUtil jwtUtil;

    public BookmarkController(BookmarkService bookmarkService, JwtUtil jwtUtil) {
        this.bookmarkService = bookmarkService;
        this.jwtUtil = jwtUtil;
    }

    // ----------------- Bookmark Endpoints -----------------
    // --- Add a bookmark (requires authorization) ---
    @PostMapping
    public ResponseEntity<Map<String, Object>> addBookmark(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam("materialId") Long materialId
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(
                bookmarkService.saveBookmark(userId, materialId)
        );
    }

    // --- Get a bookmark by Id (public) ---
    @GetMapping("/{bookmarkId}")
    public ResponseEntity<Optional<Bookmark>> getBookmarkById(@PathVariable("bookmarkId") Long bookmarkId) {
        return ResponseEntity.ok(
                bookmarkService.getById(bookmarkId)
        );
    }

    // --- Get all bookmarks for current user (requires authorization) ---
    @GetMapping("/me")
    public ResponseEntity<List<Bookmark>> getMyBookmarks(
            @RequestHeader("Authorization") String authHeader
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(
                bookmarkService.getAllForUser(userId)
        );
    }

    // --- Search bookmarks for current user (requires authorization) ---
    @GetMapping("/me/search")
    public ResponseEntity<List<Bookmark>> searchMyBookmarks(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam("keyword") String keyword
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(
                bookmarkService.searchByKeyword(userId, keyword)
        );
    }

    // --- Remove a bookmark (requires authorization) ---
    @DeleteMapping("/{bookmarkId}")
    public ResponseEntity<Map<String, Object>> removeBookmark(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable("bookmarkId") Long bookmarkId
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(
                bookmarkService.removeBookmark(bookmarkId)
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
