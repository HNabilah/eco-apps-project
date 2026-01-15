package com.ecoapp.backend.service;

import com.ecoapp.backend.dao.CommunityDAO;
import com.ecoapp.backend.dao.ForumPostDAO;
import com.ecoapp.backend.dao.UserDAO;
import com.ecoapp.backend.entity.ForumPost;
import com.ecoapp.backend.entity.ForumComment;
import com.ecoapp.backend.entity.Community;
import com.ecoapp.backend.entity.User;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ForumPostService {

    private final ForumPostDAO forumPostDAO;
    private final CommunityDAO communityDAO;
    private final UserDAO userDAO;

    public ForumPostService(ForumPostDAO forumPostDAO, CommunityDAO communityDAO, UserDAO userDAO) {
        this.forumPostDAO = forumPostDAO;
        this.communityDAO = communityDAO;
        this.userDAO = userDAO;
    }

    // --- Create a new forum post ---
    public Map<String, Object> createForumPost(Integer userId, Integer communityId, String title, String content) {
        Map<String, Object> response = new HashMap<>();

        try {
            ForumPost post = new ForumPost();
            post.setTitle(title);
            post.setContent(content);
            post.setCreatedAt(LocalDateTime.now());
            User user = userDAO.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            Community community = communityDAO.findById(communityId)
                    .orElseThrow(() -> new RuntimeException("Community not found"));
            post.setUser(user);
            post.setCommunity(community);

            forumPostDAO.save(post);
            response.put("success", true);
            response.put("message", "Forum post created");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to create forum post");
        }

        return response;
    }

    // --- Update a new forum post ---
    public Map<String, Object> updateForumPost(Integer forumPostId, String title, String content) {
        Map<String, Object> response = new HashMap<>();

        try {
            // Find the post from DB
            ForumPost post = forumPostDAO.findById(forumPostId)
                    .orElseThrow(() -> new RuntimeException("Forum post not found"));
            // Update accordingly
            post.setTitle(title);
            post.setContent(content);
            post.setUpdatedAt(LocalDateTime.now());

            forumPostDAO.save(post);
            response.put("success", true);
            response.put("message", "Forum post updated");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to update forum post");
        }

        return response;
    }

    // --- Delete forum post ---
    public Map<String, Object> deleteForumPost(Integer forumPostId) {
        Map<String, Object> response = new HashMap<>();

        try {
            // Find the post from DB
            ForumPost post = forumPostDAO.findById(forumPostId)
                    .orElseThrow(() -> new RuntimeException("Forum post not found"));
            
                    forumPostDAO.delete(post);

            response.put("success", true);
            response.put("message", "Forum post deleted");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to delete forum post");
        }

        return response;
    }

    // --- Get a forum post by ID ---
    public Optional<ForumPost> getPostById(Integer forumPostId) {
        return forumPostDAO.findById(forumPostId);
    }

    // --- Get a forum post's comments ---
    public List<ForumComment> getForumPostComments(Integer forumPostId) {
        // Find the post from DB
        ForumPost post = forumPostDAO.findById(forumPostId)
                .orElseThrow(() -> new RuntimeException("Forum comment not found"));
        return post.getComments();
    }

    // --- Increment like count ---
    public Map<String, Object> likeForumPost(Integer forumPostId) {
        Map<String, Object> response = new HashMap<>();
        try {
            // Find the post from DB
            ForumPost post = forumPostDAO.findById(forumPostId)
                    .orElseThrow(() -> new RuntimeException("Forum post not found"));
            
            // Increment like count
            post.setLikeCount(post.getLikeCount() + 1);
            forumPostDAO.save(post);
            response.put("success", true);
            response.put("message", "Forum post liked");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to like forum post");
        }
        return response;
    }

// --- Increment share count ---
    public Map<String, Object> shareForumPost(Integer forumPostId) {
        Map<String, Object> response = new HashMap<>();
        try {
            // Find the post from DB
            ForumPost post = forumPostDAO.findById(forumPostId)
                    .orElseThrow(() -> new RuntimeException("Forum post not found"));
            // Increment share count
            post.setShareCount(post.getShareCount() + 1);
            forumPostDAO.save(post);
            response.put("success", true);
            response.put("message", "Forum post shared");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to share forum post");
        }
        return response;
    }

}
