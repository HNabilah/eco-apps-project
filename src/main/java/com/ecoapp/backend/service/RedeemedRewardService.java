package com.ecoapp.backend.service;

import com.ecoapp.backend.dao.RedeemedRewardDAO;
import com.ecoapp.backend.dao.RewardDAO;
import com.ecoapp.backend.dao.UserDAO;
import com.ecoapp.backend.entity.RedeemedReward;
import com.ecoapp.backend.entity.Reward;
import com.ecoapp.backend.entity.User;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class RedeemedRewardService {

    private final RedeemedRewardDAO redeemedRewardDAO;
    private final UserDAO userDAO;
    private final RewardDAO rewardDAO;

    public RedeemedRewardService(RedeemedRewardDAO redeemedRewardDAO, UserDAO userDAO, RewardDAO rewardDAO) {
        this.redeemedRewardDAO = redeemedRewardDAO;
        this.userDAO = userDAO;
        this.rewardDAO = rewardDAO;
    }

    // --- Redeem a reward ---
    public Map<String, Object> redeemReward(Integer userId, Integer rewardId) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = userDAO.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            Reward reward = rewardDAO.findById(rewardId)
                    .orElseThrow(() -> new RuntimeException("Reward not found"));

            // Check availability
            if (!reward.getIsActive()) {
                response.put("success", false);
                response.put("message", "Reward is inactive");
                return response;
            }

            if (reward.getQuantityLeft() <= 0) {
                response.put("success", false);
                response.put("message", "Reward is out of stock");
                return response;
            }

            // Reduce quantity safely
            reward.setQuantityLeft(reward.getQuantityLeft() - 1);
            rewardDAO.save(reward);

            // Save redeemed record
            RedeemedReward redeemedReward = new RedeemedReward();
            redeemedReward.setUser(user);
            redeemedReward.setReward(reward);
            redeemedReward.setRedeemedAt(LocalDateTime.now());
            redeemedReward.setStatus("SUCCESS");
            redeemedRewardDAO.save(redeemedReward);

            response.put("success", true);
            response.put("message", "Reward redeemed successfully");
            response.put("redeemedReward", redeemedReward);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to redeem reward: " + e.getMessage());
        }
        return response;
    }

    // --- Get a redeemed reward ---
    public Optional<RedeemedReward> getById(Long id) {
        return redeemedRewardDAO.findById(id);
    }

    // --- Get all redeemed rewards for a user ---
    public List<RedeemedReward> getAllRedeemedRewardsForUser(Integer userId) {
        return redeemedRewardDAO.findByUserUserIdOrderByRedeemedAtDesc(userId);
    }
}
