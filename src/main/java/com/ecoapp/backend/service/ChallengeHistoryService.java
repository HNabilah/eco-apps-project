package com.ecoapp.backend.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.ecoapp.backend.dao.ChallengeDAO;
import com.ecoapp.backend.dao.ChallengeHistoryDAO;
import com.ecoapp.backend.dao.UserDAO;
import com.ecoapp.backend.dao.UserProfileDAO;
import com.ecoapp.backend.entity.Challenge;
import com.ecoapp.backend.entity.ChallengeHistory;
import com.ecoapp.backend.entity.User;
import com.ecoapp.backend.entity.UserProfile;

@Service
public class ChallengeHistoryService {

    private final ChallengeHistoryDAO challengeHistoryDAO;
    private final ChallengeDAO challengeDAO;
    private final UserDAO userDAO;
    private final UserProfileDAO userProfileDAO;

    public ChallengeHistoryService(ChallengeHistoryDAO challengeHistoryDAO,
            ChallengeDAO challengeDAO,
            UserDAO userDAO, UserProfileDAO userProfileDAO) {
        this.challengeHistoryDAO = challengeHistoryDAO;
        this.challengeDAO = challengeDAO;
        this.userDAO = userDAO;
        this.userProfileDAO = userProfileDAO;
    }

    // --- Join a challenge ---
    public Map<String, Object> joinChallenge(Integer userId, Integer challengeId) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = userDAO.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
            Challenge challenge = challengeDAO.findById(challengeId).orElseThrow(() -> new RuntimeException("Challenge not found"));

            // Check if already joined
            if (challengeHistoryDAO.existsByUserUserIdAndChallengeChallengeId(userId, challengeId)) {
                response.put("success", false);
                response.put("message", "Already joined this challenge");
                return response;
            }

            ChallengeHistory history = new ChallengeHistory();
            history.setUser(user);
            history.setChallenge(challenge);
            history.setAssignedDate(LocalDateTime.now());
            history.setStatus("JOINED");
            history.setProgress(0); // start with 0 progress

            challengeHistoryDAO.save(history);

            response.put("success", true);
            response.put("message", "Challenge joined successfully");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to join challenge: " + e.getMessage());
        }
        return response;
    }

    // --- Get a User challenge history in a community ---
    public List<ChallengeHistory> getUserChallengeHistoryByCommunity(Integer userId, Integer communityId) {
        return challengeHistoryDAO
                .findByUserUserIdAndChallengeCommunityCommunityIdOrderByAssignedDateDesc(userId, communityId);
    }

    // --- Complete / update progress ---
    public Map<String, Object> updateProgress(Long historyId, Integer progress) {
        Map<String, Object> response = new HashMap<>();

        try {
            // Get the user history from DB
            ChallengeHistory history = challengeHistoryDAO.findById(historyId)
                    .orElseThrow(() -> new RuntimeException("Challenge history not found"));

            Challenge challenge = history.getChallenge();

            // Calculate total progress of all users
            int totalProgress = challengeHistoryDAO.sumProgressByChallengeId(challenge.getChallengeId());

            // Compute remaining target for numeric challenges
            int remaining = challenge.getTarget() - totalProgress;

            if (remaining <= 0) {
                response.put("success", false);
                response.put("message", "Challenge already completed");
                return response;
            }

            if (!challenge.isBinary() && progress != null) {
                // Numeric challenge: cap user's input to remaining
                int newProgress = Math.min(progress, remaining);
                history.setProgress(history.getProgress() + newProgress);
            } else {
                // Binary or daily tick: mark as 1
                history.setProgress(1);
                history.setStatus("COMPLETED");
            }

            // Save updated history
            challengeHistoryDAO.save(history);

            // Recalculate total progress after update
            int updatedTotalProgress = challengeHistoryDAO.sumProgressByChallengeId(challenge.getChallengeId());

            // If total progress reaches or exceeds target, mark challenge as completed
            if (updatedTotalProgress >= challenge.getTarget()) {
                challenge.setStatus("COMPLETED");
                challengeDAO.save(challenge);

                // Update all users' histories to completed
                List<ChallengeHistory> allHistories = challengeHistoryDAO.findByChallengeChallengeId(challenge.getChallengeId());
                for (ChallengeHistory h : allHistories) {
                    if (!h.getStatus().equalsIgnoreCase("LEFT")) {
                        h.setStatus("COMPLETED");
                        h.setCompletedDate(LocalDateTime.now());
                    }

                    // Calculate contribution points proportionally
                    double contributionRatio = (double) h.getProgress() / updatedTotalProgress;
                    int awardedPoints = (int) Math.round(contributionRatio * challenge.getPoints());
                    h.setPointsEarned(awardedPoints);

                    challengeHistoryDAO.save(h);

                    // Update user points
                    User user = history.getUser();
                    if (user != null && user.getUserProfile() != null) {
                        UserProfile userProfile = user.getUserProfile();
                        userProfile.setTotalPoints(userProfile.getTotalPoints() + awardedPoints);
                        userProfileDAO.save(userProfile);
                    }
                }
            }

            response.put("success", true);
            response.put("message", "Progress updated successfully");

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to update progress: " + e.getMessage());
        }

        return response;
    }

    // --- Leave challenge ---
    public Map<String, Object> leaveChallenge(Long historyId) {
        Map<String, Object> response = new HashMap<>();
        try {
            ChallengeHistory history = challengeHistoryDAO.findById(historyId)
                    .orElseThrow(() -> new RuntimeException("Challenge history not found"));

            history.setStatus("LEFT");
            challengeHistoryDAO.save(history);

            response.put("success", true);
            response.put("message", "Left challenge successfully");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to leave challenge: " + e.getMessage());
        }
        return response;
    }

    // --- Fetch a history by Id ---
    public Optional<ChallengeHistory> getById(Long historyId) {
        return challengeHistoryDAO.findById(historyId);
    }
}
