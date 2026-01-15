package com.ecoapp.backend.controller;

import java.util.Map;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecoapp.backend.entity.ForumComment;
import com.ecoapp.backend.entity.ForumPost;
import com.ecoapp.backend.service.ForumCommentService;
import com.ecoapp.backend.service.ForumPostService;
import com.ecoapp.backend.util.JwtUtil;

@RestController
@RequestMapping("/api/forum")
public class ForumController {

    private final ForumPostService forumPostService;
    private final ForumCommentService forumCommentService;
    private final JwtUtil jwtUtil;

    public ForumController(ForumPostService forumPostService,
            ForumCommentService forumCommentService,JwtUtil jwtUtil) {
        this.forumPostService = forumPostService;
        this.forumCommentService = forumCommentService;
        this.jwtUtil = jwtUtil;
    }

    // ----------------- Forum Post Endpoints -----------------

    // --- Create a new post ---
    @PostMapping("/posts")
    public ResponseEntity<Map<String, Object>> createPost(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam("communityId") Integer communityId,
            @RequestParam("title") String title,
            @RequestParam("content") String content) {

        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) return unauthorizedResponse();

        return ResponseEntity.ok(forumPostService.createForumPost(userId, communityId, title, content));
    }

    // --- Update a post ---
    @PutMapping("/posts/{postId}")
    public ResponseEntity<Map<String, Object>> updatePost(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable("postId") Integer postId,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "content", required = false) String content) {

        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) return unauthorizedResponse();

        return ResponseEntity.ok(forumPostService.updateForumPost(postId, title, content));
    }

    // --- Delete a post ---
    @DeleteMapping("/posts/{postId}")
    public ResponseEntity<Map<String, Object>> deletePost(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable("postId") Integer postId) {

        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) return unauthorizedResponse();

        return ResponseEntity.ok(forumPostService.deleteForumPost(postId));
    }

    // --- Like a post ---
    @PostMapping("/posts/{postId}/likes")
    public ResponseEntity<Map<String, Object>> likePost(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable("postId") Integer postId) {

        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) return unauthorizedResponse();

        return ResponseEntity.ok(forumPostService.likeForumPost(postId));
    }

    // --- Share a post ---
    @PostMapping("/posts/{postId}/shares")
    public ResponseEntity<Map<String, Object>> sharePost(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable("postId") Integer postId) {

        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) return unauthorizedResponse();

        return ResponseEntity.ok(forumPostService.shareForumPost(postId));
    }

    // --- Get a forum post by ID (public) --- 
    @GetMapping("/posts/{postId}")
    public ResponseEntity<Optional<ForumPost>> getPostById(@PathVariable("postId") Integer postId) {
        return ResponseEntity.ok(forumPostService.getPostById(postId));
    }

    // --- Get all comments for a post (public) ---
    @GetMapping("/posts/{postId}/comments")
    public ResponseEntity<List<ForumComment>> getCommentsForPost(@PathVariable("postId") Integer postId) {
        return ResponseEntity.ok(forumPostService.getForumPostComments(postId));
    }

    // ----------------- Forum Comment Endpoints -----------------
    
    // --- Add a comment to a post ---
    @PostMapping("/posts/{postId}/comments")
    public ResponseEntity<Map<String, Object>> addComment(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable("postId") Integer postId,
            @RequestParam("content") String content) {

        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) return unauthorizedResponse();

        return ResponseEntity.ok(forumCommentService.addCommentToPost(postId, userId, content));
    }

    // --- Reply to a comment ---
    @PostMapping("/comments/{parentCommentId}/replies")
    public ResponseEntity<Map<String, Object>> addReply(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable("parentCommentId") Long parentCommentId,
            @RequestParam("content") String content) {

        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) return unauthorizedResponse();

        return ResponseEntity.ok(forumCommentService.addReplyToComment(parentCommentId, userId, content));
    }

    // --- Get a forum comment by ID (public)--- 
    @GetMapping("/comments/{commentId}")
    public ResponseEntity<Optional<ForumComment>> getCommentById(@PathVariable("commentId") Long commentId) {
        return ResponseEntity.ok(forumCommentService.getCommentById(commentId));
    }

    // --- Update a comment ---
     @PutMapping("/comments/{commentId}")
    public ResponseEntity<Map<String, Object>> updateComment(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable(value = "commentId", required = false) Long commentId,
            @RequestParam(value = "content", required = false) String content) {

        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) return unauthorizedResponse();

        return ResponseEntity.ok(forumCommentService.updateComment(commentId, content));
    }

    // --- Delete a comment ---
    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<Map<String, Object>> deleteComment(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable("commentId") Long commentId) {

        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) return unauthorizedResponse();

        return ResponseEntity.ok(forumCommentService.deleteForumComment(commentId));
    }

    // --- Like a comment ---
    @PostMapping("/comments/{commentId}/likes")
    public ResponseEntity<Map<String, Object>> likeComment(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable("commentId") Long commentId) {

        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) return unauthorizedResponse();

        return ResponseEntity.ok(forumCommentService.likeComment(commentId));
    }

    //  --- Share a comment ---
    @PostMapping("/comments/{commentId}/shares")
    public ResponseEntity<Map<String, Object>> shareComment(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable("commentId") Long commentId) {

        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) return unauthorizedResponse();

        return ResponseEntity.ok(forumCommentService.shareComment(commentId));
    }

    // --- Get replies for a comment (public) ---
    @GetMapping("/comments/{commentId}/replies")
    public ResponseEntity<List<ForumComment>> getRepliesForComment(@PathVariable("commentId") Long commentId) {
        return ResponseEntity.ok(forumCommentService.getCommentReplies(commentId));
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
