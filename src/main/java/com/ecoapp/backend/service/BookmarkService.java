package com.ecoapp.backend.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.ecoapp.backend.dao.BookmarkDAO;
import com.ecoapp.backend.dao.LearningMaterialDAO;
import com.ecoapp.backend.dao.UserDAO;
import com.ecoapp.backend.entity.Bookmark;
import com.ecoapp.backend.entity.LearningMaterial;
import com.ecoapp.backend.entity.User;

@Service
public class BookmarkService {

    private final BookmarkDAO bookmarkDAO;
    private final UserDAO userDAO;
    private final LearningMaterialDAO learningMaterialDAO;

    public BookmarkService(BookmarkDAO bookmarkDAO, UserDAO userDAO, LearningMaterialDAO learningMaterialDAO) {
        this.bookmarkDAO = bookmarkDAO;
        this.userDAO = userDAO;
        this.learningMaterialDAO = learningMaterialDAO;
    }

    // --- Save Bookmark ---
    public Map<String, Object> saveBookmark(Integer userId, Long materialId) {
        Bookmark bookmark = new Bookmark();

        // Find the user from DB
        User user = userDAO.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Find the material from DB
        LearningMaterial material = learningMaterialDAO.findById(materialId.intValue())
                .orElseThrow(() -> new RuntimeException("Material not found"));

        Map<String, Object> response = new HashMap<>();

        if (user != null && material != null) {
            bookmark.setUser(user);
            bookmark.setCreatedAt(LocalDateTime.now());
            bookmark.setMaterial(material);

            bookmarkDAO.save(bookmark);

            response.put("success", true);
            response.put("message", "bookmark saved");
        } else {
            response.put("success", false);
            response.put("message", "user or material not found");
        }
        return response;

    }

    // --- Get Bookmark by Id ---
    public Optional<Bookmark> getById(Long bookmarkId) {
        return bookmarkDAO.findById(bookmarkId);
    }

    // --- Get All Bookmarks for a user ---
    public List<Bookmark> getAllForUser(Integer userId) {
        return bookmarkDAO.findByUserUserIdOrderByCreatedAtDesc(userId);
    }

    // --- Search bookmark by keyword ---
    public List<Bookmark> searchByKeyword(Integer userId, String keyword) {
        return bookmarkDAO.searchByUserIdAndKeyword(userId, keyword);
    }

    // --- Remove Bookmark ---
    public Map<String, Object> removeBookmark(Long bookmarkId) {
        Map<String, Object> response = new HashMap<>();
        try {
            bookmarkDAO.deleteById(bookmarkId);
            response.put("success", true);
            response.put("message", "bookmark deleted");
        } catch (Exception ex) {
            response.put("success", false);
            response.put("message", "failed to delete bookmark");
        }
        return response;
    }
}
