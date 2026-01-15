package com.ecoapp.backend.service;

import com.ecoapp.backend.dao.PreferenceDAO;
import com.ecoapp.backend.dao.UserDAO;
import com.ecoapp.backend.entity.Preference;
import com.ecoapp.backend.entity.User;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PreferenceService {

    private final PreferenceDAO preferenceDAO;
    private final UserDAO userDAO;

    public PreferenceService(PreferenceDAO preferenceDAO, UserDAO userDAO) {
        this.preferenceDAO = preferenceDAO;
        this.userDAO = userDAO;
    }

    // --- Create a preference ---
    public Map<String, Object> createPreference(String category, Integer userId) {
        Map<String, Object> response = new HashMap<>();

        try {
            User user = userDAO.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Check if preference exists
            boolean exists = preferenceDAO
                    .existsByUserUserIdAndCategory(userId, category);

            if (exists) {
                response.put("success", false);
                response.put("message", "Preference already exists");
                return response;
            }

            Preference preference = new Preference();
            preference.setCategory(category);
            preference.setUser(user);

            preferenceDAO.save(preference);

            response.put("success", true);
            response.put("message", "Preference created successfully");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to create preference: " + e.getMessage());
        }

        return response;
    }

    // --- Delete a preference ---
    public Map<String, Object> deletePreference(Long preferenceId) {
        Map<String, Object> response = new HashMap<>();

        try {
            Preference preference = preferenceDAO.findById(preferenceId)
                    .orElseThrow(() -> new RuntimeException("Preference not found"));

            preferenceDAO.delete(preference);

            response.put("success", true);
            response.put("message", "Preference deleted successfully");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to delete preference: " + e.getMessage());
        }

        return response;
    }

    // --- Get a preference ---
    public Optional<Preference> getById(Long id) {
        return preferenceDAO.findById(id);
    }

    // --- Get All Preferences for a user ---
    public List<Preference> getAllPreferencesForUser(Integer userId) {
        return preferenceDAO.findByUserUserId(userId);
    }

    // --- Auto update preference when user views content ---
    public void recordPreference(Integer userId, String category) {
        if (category == null || category.isBlank()) return;

        Optional<User> userOpt = userDAO.findById(userId);
        if (userOpt.isEmpty()) return;

        Preference preference = preferenceDAO
                .findByUserUserIdAndCategory(userId, category)
                .orElseGet(() -> {
                    Preference p = new Preference();
                    p.setUser(userOpt.get());
                    p.setCategory(category);
                    p.setWeight(0);
                    return p;
                });

        preference.setWeight(preference.getWeight() + 1);
        preferenceDAO.save(preference);
    }
    public void increasePreferenceWeight(Integer userId, String category) {
        Preference preference = preferenceDAO
                .findByUserUserIdAndCategory(userId, category)
                .orElse(null);

        if (preference == null) {
            // create new preference
            preference = new Preference();
            preference.setUser(userDAO.findById(userId).orElseThrow());
            preference.setCategory(category);
            preference.setWeight(1);
        } else {
            preference.setWeight(preference.getWeight() + 1);
        }

        preferenceDAO.save(preference);
    }


}
