package com.ecoapp.backend.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.ecoapp.backend.dao.ForumCommentDAO;
import com.ecoapp.backend.dao.ForumPostDAO;
import com.ecoapp.backend.dao.UserDAO;
import com.ecoapp.backend.entity.ForumComment;
import com.ecoapp.backend.entity.ForumPost;
import com.ecoapp.backend.entity.User;

@Service
public class ForumCommentService {

    private final ForumCommentDAO forumCommentDAO;
    private final ForumPostDAO forumPostDAO;
    private final UserDAO userDAO;

    public ForumCommentService(ForumCommentDAO forumCommentDAO, ForumPostDAO forumPostDAO, UserDAO userDAO) {
        this.forumCommentDAO = forumCommentDAO;
        this.forumPostDAO = forumPostDAO;
        this.userDAO = userDAO;
    }

    // --- Add a comment to a post ---
    public Map<String, Object> addCommentToPost(Integer postId, Integer userId, String content) {
        Map<String, Object> response = new HashMap<>();
        try {
            // Find the post from DB
            ForumPost post = forumPostDAO.findById(postId)
                    .orElseThrow(() -> new RuntimeException("Forum post not found"));

            // Find user from DB
            User user = userDAO.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            ForumComment comment = new ForumComment();
            comment.setForumPost(post);
            comment.setUser(user);
            comment.setContent(content);
            comment.setCreatedAt(LocalDateTime.now());

            forumCommentDAO.save(comment);

            response.put("success", true);
            response.put("message", "Comment added");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to add comment: " + e.getMessage());
        }
        return response;
    }

    // --- Add a reply to a comment ---
    public Map<String, Object> addReplyToComment(Long parentCommentId, Integer userId, String content) {
        Map<String, Object> response = new HashMap<>();
        try {
            // Find the parent comment from DB
            ForumComment parent = forumCommentDAO.findById(parentCommentId)
                    .orElseThrow(() -> new RuntimeException("Parent comment not found"));

            // Find the user from DB
            User user = userDAO.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            ForumComment reply = new ForumComment();
            reply.setForumPost(parent.getForumPost());
            reply.setUser(user);
            reply.setParentComment(parent);
            reply.setContent(content);
            reply.setCreatedAt(LocalDateTime.now());

            forumCommentDAO.save(reply);

            response.put("success", true);
            response.put("message", "Reply added");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to add reply: " + e.getMessage());
        }
        return response;
    }

    // --- Update a comment ---
    public Map<String, Object> updateComment(Long commentId, String content) {
        Map<String, Object> response = new HashMap<>();
        try {
            // Find the comment from DB
            ForumComment comment = forumCommentDAO.findById(commentId)
                    .orElseThrow(() -> new RuntimeException("Comment not found"));

            // Update content
            comment.setContent(content);
            forumCommentDAO.save(comment);

            response.put("success", true);
            response.put("message", "Comment updated");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to update comment: " + e.getMessage());
        }
        return response;
    }

    // --- Like a comment ---
    public Map<String, Object> likeComment(Long commentId) {
        Map<String, Object> response = new HashMap<>();
        try {
            // Find the comment from DB
            ForumComment comment = forumCommentDAO.findById(commentId)
                    .orElseThrow(() -> new RuntimeException("Comment not found"));

            // Update like count
            comment.setLikeCount(comment.getLikeCount() + 1);
            forumCommentDAO.save(comment);

            response.put("success", true);
            response.put("message", "Comment liked");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to like comment: " + e.getMessage());
        }
        return response;
    }

    // --- Share a comment ---
    public Map<String, Object> shareComment(Long commentId) {
        Map<String, Object> response = new HashMap<>();
        try {
            // Find the comment from DB
            ForumComment comment = forumCommentDAO.findById(commentId)
                    .orElseThrow(() -> new RuntimeException("Comment not found"));

            // Update the share count
            comment.setShareCount(comment.getShareCount() + 1);
            forumCommentDAO.save(comment);

            response.put("success", true);
            response.put("message", "Comment shared");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to share comment: " + e.getMessage());
        }
        return response;
    }

    // --- Get forum comment by ID ---
    public Optional<ForumComment> getCommentById(Long id) {
        return forumCommentDAO.findById(id);
    }

    // --- Delete a forum comment ---
    public Map<String, Object> deleteForumComment(Long commentId) {
        Map<String, Object> response = new HashMap<>();

        try {
            // Find the comment from DB
            ForumComment comment = forumCommentDAO.findById(commentId).orElse(null);

            forumCommentDAO.delete(comment);
            response.put("success", true);
            response.put("message", "Forum comment deleted");

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to delete forum comment");
        }
        return response;
    }

    // --- Get a forum comment's replies ---
    public List<ForumComment> getCommentReplies(Long commentId) {
        // Find the comment from DB
        ForumComment comment = forumCommentDAO.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Forum comment not found"));
        return comment.getChildComments();
    }

}
