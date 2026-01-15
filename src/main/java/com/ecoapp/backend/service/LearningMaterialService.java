package com.ecoapp.backend.service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecoapp.backend.dao.LearningMaterialDAO;
import com.ecoapp.backend.dao.CommunityDAO;
import com.ecoapp.backend.dao.UserDAO;
import com.ecoapp.backend.dao.ViewingHistoryDAO;
import com.ecoapp.backend.entity.LearningMaterial;
import com.ecoapp.backend.entity.Preference;
import com.ecoapp.backend.entity.User;
import com.ecoapp.backend.entity.Community;

@Service
@Transactional
public class LearningMaterialService {

    private final ViewingHistoryDAO viewingHistoryDAO;
    private final LearningMaterialDAO learningMaterialDAO;
    private final UserDAO userDAO;
    private final CommunityDAO communityDAO;

    public LearningMaterialService(LearningMaterialDAO learningMaterialDAO, UserDAO userDAO, ViewingHistoryDAO viewingHistoryDAO, CommunityDAO communityDAO) {
        this.learningMaterialDAO = learningMaterialDAO;
        this.userDAO = userDAO;
        this.viewingHistoryDAO = viewingHistoryDAO;
        this.communityDAO = communityDAO;
    }

    // --- Create a learning material ---
    public Map<String, Object> createMaterial(String title, String type, String contentUrl, String category, Integer userId, Integer communityId) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = userDAO.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
            Community community = communityDAO.findById(communityId).orElseThrow(() -> new RuntimeException("community not found"));
            LearningMaterial material = new LearningMaterial();
            material.setTitle(title);
            material.setType(type);
            material.setCategory(category);
            material.setContentUrl(contentUrl);
            material.setCreatedBy(user);
            material.setPublishedAt(LocalDateTime.now());
            material.setCommunity(community);

            learningMaterialDAO.save(material);
            response.put("success", true);
            response.put("message", "Learning material created");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to create material: " + e.getMessage());
        }
        return response;
    }

    // --- Get material by ID ---
    public Optional<LearningMaterial> getMaterialById(Integer materialId) {
        return learningMaterialDAO.findById(materialId);
    }

    // --- Get latest materials for a community ---
    public List<LearningMaterial> getLatestMaterials(Integer communityId, int limit) {
        return learningMaterialDAO
                .findByCommunityCommunityIdOrderByPublishedAtDesc(communityId)
                .stream()
                .limit(Math.max(0, limit))
                .collect(Collectors.toList());
    }

    // --- Get recommended materials for a user in a community ---
    public List<LearningMaterial> getRecommendedMaterials(Integer userId, Integer communityId, int limit) {
        // Get user preferences
        List<Preference> preferences = userDAO.findById(userId)
                .map(User::getPreferences)
                .orElse(Collections.emptyList());

        // Fetch all materials in the community
        List<LearningMaterial> allMaterials = learningMaterialDAO
                .findByCommunityCommunityIdOrderByPublishedAtDesc(communityId);

        if (preferences.isEmpty()) {
            return allMaterials.stream()
                    .limit(Math.max(0, limit))
                    .collect(Collectors.toList());
        }

        // Cleaned preference categories
        Set<String> preferredCategories = preferences.stream()
                .map(Preference::getCategory)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        if (preferredCategories.isEmpty()) {
            return allMaterials.stream()
                    .limit(Math.max(0, limit))
                    .collect(Collectors.toList());
        }

        // Separate preferred and other materials
        List<LearningMaterial> preferredMaterials = new ArrayList<>();
        List<LearningMaterial> otherMaterials = new ArrayList<>();

        // Check for category match
        for (LearningMaterial material : allMaterials) {
            String category = material.getCategory() != null ? material.getCategory().toLowerCase() : "";
            boolean matches = preferredCategories.stream().anyMatch(category::contains);
            if (matches) {
                preferredMaterials.add(material);
            } else {
                otherMaterials.add(material);
            }
        }

        List<LearningMaterial> recommended = new ArrayList<>(preferredMaterials);
        recommended.addAll(otherMaterials);

        return recommended.stream()
                .limit(Math.max(0, limit))
                .collect(Collectors.toList());
    }

    // --- Get popular materials in a community ---
    public List<LearningMaterial> getPopularMaterials(Integer communityId, int topN) {
        // Fetch all learning materials for a community
        return learningMaterialDAO.findByCommunityCommunityIdOrderByPublishedAtDesc(communityId).stream()
                .sorted((m1, m2) -> Long.compare(
                    viewingHistoryDAO.countByItemId(m2.getMaterialId().longValue()),
                    viewingHistoryDAO.countByItemId(m1.getMaterialId().longValue())
                ))
                .limit(Math.max(0, topN))
                .collect(Collectors.toList());
    }

    // --- Update material ---
    public Map<String, Object> updateMaterial(Integer materialId, String title, String type, String contentUrl, String category) {
        Map<String, Object> response = new HashMap<>();
        try {
            // Find the material from DB
            LearningMaterial material = learningMaterialDAO.findById(materialId)
                    .orElseThrow(() -> new RuntimeException("Material not found"));

            // Update accordingly
            if (title != null) {
                material.setTitle(title);
            }
            if (type != null) {
                material.setType(type);
            }
            if (contentUrl != null) {
                material.setContentUrl(contentUrl);
            }
            if (category != null) {
                material.setCategory(category);
            }

            learningMaterialDAO.save(material);
            response.put("success", true);
            response.put("message", "Material updated");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to update material: " + e.getMessage());
        }
        return response;
    }

    // --- Delete material ---
    public Map<String, Object> deleteMaterial(Integer materialId) {
        Map<String, Object> response = new HashMap<>();
        try {
            // Find material from DB
            LearningMaterial material = learningMaterialDAO.findById(materialId)
                    .orElseThrow(() -> new RuntimeException("Material not found"));
            // Delete
            learningMaterialDAO.delete(material);

            response.put("success", true);
            response.put("message", "Material deleted");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to delete material: " + e.getMessage());
        }
        return response;
    }

    // --- Search learning materials by keyword ---
    public List<LearningMaterial> findMaterialsByKeyword(String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            return learningMaterialDAO.findAll();
        }
        return learningMaterialDAO.searchByKeyword(keyword.toLowerCase());
    }

    // --- Get today recommendation ---
    public LearningMaterial getTodaysRecommendation(Integer communityId, Integer userId) {
        // 1. Recommended based on user preference
        List<LearningMaterial> recommended = getRecommendedMaterials(userId, communityId, 10);

        // 2. Latest materials
        List<LearningMaterial> latest = getLatestMaterials(communityId, 10);

        // 3. Popular materials 
        List<LearningMaterial> popular = getPopularMaterials(communityId, 10);

        // Combine all three lists
        List<LearningMaterial> combined = new ArrayList<>();
        combined.addAll(recommended);
        combined.addAll(latest);
        combined.addAll(popular);

        // Remove duplicates based on materialId
        Map<Integer, LearningMaterial> uniqueMap = combined.stream()
                .collect(Collectors.toMap(
                        LearningMaterial::getMaterialId,
                        lm -> lm,
                        (existing, replacement) -> existing // keep the first occurrence
                ));

        // Convert to list again
        List<LearningMaterial> uniqueList = new ArrayList<>(uniqueMap.values());

        // Shuffle to randomize
        Collections.shuffle(uniqueList);

        // Pick the first one as today’s recommendation
        return uniqueList.isEmpty() ? null : uniqueList.get(0);
    }


}
