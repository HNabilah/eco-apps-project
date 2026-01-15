package com.ecoapp.backend.service;

import com.ecoapp.backend.dao.GlobalNewsDAO;
import com.ecoapp.backend.dao.LearningMaterialDAO;
import com.ecoapp.backend.dao.UserDAO;
import com.ecoapp.backend.dao.ViewingHistoryDAO;
import com.ecoapp.backend.entity.GlobalNews;
import com.ecoapp.backend.entity.LearningMaterial;
import com.ecoapp.backend.entity.User;
import com.ecoapp.backend.entity.ViewingHistory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ViewingHistoryService {

    private final ViewingHistoryDAO viewingHistoryDAO;
    private final UserDAO userDAO;
    private final LearningMaterialDAO learningMaterialDAO;
    private final GlobalNewsDAO globalNewsDAO;

    public ViewingHistoryService(ViewingHistoryDAO viewingHistoryDAO,
            UserDAO userDAO,
            LearningMaterialDAO learningMaterialDAO,
            GlobalNewsDAO globalNewsDAO) {
        this.viewingHistoryDAO = viewingHistoryDAO;
        this.userDAO = userDAO;
        this.learningMaterialDAO = learningMaterialDAO;
        this.globalNewsDAO = globalNewsDAO;
    }

    // --- Record a viewing ---
    public Map<String, Object> recordViewing(String itemType, Number itemId, Integer userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = userDAO.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // 1. Check if the user already viewed this item
            Optional<ViewingHistory> existingHistory = viewingHistoryDAO
                    .findByUserUserIdAndItemTypeAndItemId(userId, itemType, itemId.longValue());

            ViewingHistory history;
            if (existingHistory.isPresent()) {
                // 2a. Update existing record
                history = existingHistory.get();
                history.setViewedAt(LocalDateTime.now());
            } else {
                // 2b. Create new record
                history = new ViewingHistory();
                history.setUser(user);
                history.setItemType(itemType);
                history.setItemId(itemId.longValue());
                history.setViewedAt(LocalDateTime.now());
            }

            viewingHistoryDAO.save(history);

            response.put("success", true);
            response.put("message", "Viewing history recorded successfully");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to record viewing history: " + e.getMessage());
        }
        return response;
    }

    // --- Fetch Viewing History with Item Details ---
    public Map<String, Object> getViewingHistoryWithItem(Long historyId) {
        ViewingHistory history = viewingHistoryDAO.findById(historyId)
                .orElseThrow(() -> new RuntimeException("Viewing history not found"));

        Map<String, Object> result = new HashMap<>();
        result.put("history", history);

        if ("learning_material".equals(history.getItemType())) {
            LearningMaterial material = learningMaterialDAO
                    .findById(history.getItemId().intValue())
                    .orElse(null);
            result.put("item", material);

        } else if ("global_news".equals(history.getItemType())) {
            GlobalNews news = globalNewsDAO
                    .findById(history.getItemId())
                    .orElse(null);
            result.put("item", news);
        }

        return result;
    }

    // --- Get all learning material viewings for a user ---
    public List<ViewingHistory> getAllLearningMaterialViewings(Integer userId) {
        return viewingHistoryDAO.findByUserUserIdAndItemTypeOrderByViewedAt(userId, "learning_material");
    }

    // --- Get all global news viewings for a user ---
    public List<ViewingHistory> getAllGlobalNewsViewings(Integer userId) {
        return viewingHistoryDAO.findByUserUserIdAndItemTypeOrderByViewedAt(userId, "global_news");
    }

    // --- Search global news viewing history ---
    public List<GlobalNews> searchViewedGlobalNews(Integer userId, String keyword) {
        if (keyword == null) {
            keyword = "";
        }
        String lowerKeyword = keyword.toLowerCase();

        // IDs of viewed global news
        Set<Long> viewedIds = viewingHistoryDAO.findByUserUserIdAndItemTypeOrderByViewedAt(userId, "global_news")
                .stream()
                .map(ViewingHistory::getItemId)
                .collect(Collectors.toSet());

        // Return filtered GlobalNews list
        return globalNewsDAO.searchByKeyword(lowerKeyword)
                .stream()
                .filter(n -> viewedIds.contains(n.getNewsId()))
                .collect(Collectors.toList());
    }

    // --- Search learning materials viewing history ---
    public List<LearningMaterial> searchViewedLearningMaterials(Integer userId, String keyword) {
        if (keyword == null) {
            keyword = "";
        }
        String lowerKeyword = keyword.toLowerCase();

        // IDs of viewed learning materials
        Set<Long> viewedIds = viewingHistoryDAO.findByUserUserIdAndItemTypeOrderByViewedAt(userId, "learning_material")
                .stream()
                .map(ViewingHistory::getItemId)
                .collect(Collectors.toSet());

        // Return filtered LearningMaterial list
        return learningMaterialDAO.searchByKeyword(lowerKeyword)
                .stream()
                .filter(m -> viewedIds.contains(m.getMaterialId().longValue()))
                .collect(Collectors.toList());
    }

    // --- Combined search for frontend convenience ---
    public Map<String, Object> searchViewingHistory(Integer userId, String keyword) {
        Map<String, Object> result = new HashMap<>();
        result.put("learningMaterials", searchViewedLearningMaterials(userId, keyword)); // List<LearningMaterial>
        result.put("globalNews", searchViewedGlobalNews(userId, keyword)); // List<GlobalNews>
        return result;
    }

    public void saveView(Integer userId, String itemType, Long itemId) {

        Optional<ViewingHistory> existing =
                viewingHistoryDAO.findByUserUserIdAndItemTypeAndItemId(
                        userId, itemType, itemId
                );

        if (existing.isPresent()) {
            return; // already recorded
        }

        User user = userDAO.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        ViewingHistory history = new ViewingHistory();
        history.setUser(user);
        history.setItemType(itemType);
        history.setItemId(itemId);
        history.setViewedAt(LocalDateTime.now());
        history.setProgress(100);

        viewingHistoryDAO.save(history);
    }
}
