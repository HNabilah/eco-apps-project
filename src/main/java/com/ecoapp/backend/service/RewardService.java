package com.ecoapp.backend.service;

import com.ecoapp.backend.dao.RewardDAO;
import com.ecoapp.backend.dao.UserDAO;
import com.ecoapp.backend.entity.Reward;
import com.ecoapp.backend.entity.User;

import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;


@Service
@Transactional
public class RewardService {

    private final RewardDAO rewardDAO;
    private final UserDAO userDAO;

    public RewardService(RewardDAO rewardDAO, UserDAO userDAO) {
        this.rewardDAO = rewardDAO;
        this.userDAO = userDAO;
    }

    // --- Create a reward ---
    public Map<String, Object> createReward(String name, String description, Integer pointsRequired,
            Integer quantityProvided, Integer createdByUserId) {
        Map<String, Object> response = new HashMap<>();
        try {
            Reward reward = new Reward();
            User user = userDAO.findById(createdByUserId)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            reward.setName(name);
            reward.setDescription(description);
            reward.setPointsRequired(pointsRequired);
            reward.setQuantityProvided(quantityProvided);
            reward.setQuantityLeft(quantityProvided);
            reward.setCreatedBy(user);

            rewardDAO.save(reward);
            response.put("success", true);
            response.put("message", "Reward created successfully");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to create reward: " + e.getMessage());
        }
        return response;
    }

    // --- Update a reward ---
    public Map<String, Object> updateReward(Integer rewardId, String name, String description, Integer pointsRequired,
            Integer quantityProvided, Boolean isActive) {
        Map<String, Object> response = new HashMap<>();
        try {
            // find the reward from Db
            Reward reward = rewardDAO.findById(rewardId)
                    .orElseThrow(() -> new RuntimeException("Reward not found"));

            // Update accordingly
            reward.setName(name);
            reward.setDescription(description);
            reward.setPointsRequired(pointsRequired);
            reward.setIsActive(isActive);

            // Update quantity safely
            int redeemed = reward.getQuantityProvided() - reward.getQuantityLeft();
            if (quantityProvided < redeemed) {
                response.put("success", false);
                response.put("message", "Cannot reduce total quantity below redeemed amount: " + redeemed);
                return response;
            }
            int diff = quantityProvided - reward.getQuantityProvided();
            reward.setQuantityProvided(quantityProvided);
            reward.setQuantityLeft(reward.getQuantityLeft() + diff);

            rewardDAO.save(reward);
            response.put("success", true);
            response.put("message", "Reward updated successfully");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to update reward: " + e.getMessage());
        }
        return response;
    }

    // --- Get a reward ---
    public Optional<Reward> getById(Integer id) {
        return rewardDAO.findById(id);
    }

    // --- Get all rewards ---
    public List<Reward> getAll() {
        return rewardDAO.findAll();
    }

    // --- Delete a reward ---
    public Map<String, Object> deleteReward(Integer rewardId) {
        Map<String, Object> response = new HashMap<>();
        try {
            // find the reward from DB
            Reward reward = rewardDAO.findById(rewardId)
                    .orElseThrow(() -> new RuntimeException("Reward not found"));
            rewardDAO.delete(reward);
           
            response.put("success", true);
            response.put("message", "Reward deleted successfully");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to delete reward: " + e.getMessage());
        }
        return response;
    }

}
