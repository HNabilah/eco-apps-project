package com.ecoapp.backend.service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.ecoapp.backend.dao.ChallengeDAO;
import com.ecoapp.backend.dao.ChallengeHistoryDAO;
import com.ecoapp.backend.dao.CommunityDAO;
import com.ecoapp.backend.dao.UserDAO;
import com.ecoapp.backend.dto.ContributionDTO;
import com.ecoapp.backend.entity.Challenge;
import com.ecoapp.backend.entity.ChallengeHistory;
import com.ecoapp.backend.entity.Community;
import com.ecoapp.backend.entity.Preference;
import com.ecoapp.backend.entity.User;

@Service
public class ChallengeService {

    private final ChallengeDAO challengeDAO;
    private final ChallengeHistoryDAO challengeHistoryDAO;
    private final UserDAO userDAO;
    private final CommunityDAO communityDAO;

    public ChallengeService(ChallengeDAO challengeDAO, UserDAO userDAO, CommunityDAO communityDAO,
            ChallengeHistoryDAO challengeHistoryDAO) {
        this.challengeDAO = challengeDAO;
        this.userDAO = userDAO;
        this.communityDAO = communityDAO;
        this.challengeHistoryDAO = challengeHistoryDAO;
    }

    // --- Create Challenge ---
    public Map<String, Object> createChallenge(String title, String description, String challengeType,
            LocalDateTime startDate, LocalDateTime endDate,
            Integer communityId, Integer createdById,
            Integer points, Integer target, String challengeMode) {
        Map<String, Object> response = new HashMap<>();
        try {
            Challenge challenge = new Challenge();
            User user = userDAO.findById(createdById)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            Community community = communityDAO.findById(communityId)
                    .orElseThrow(() -> new RuntimeException("Community not found"));

            challenge.setTitle(title);
            challenge.setDescription(description);
            challenge.setChallengeType(challengeType);
            challenge.setStartDate(startDate);
            challenge.setEndDate(endDate);
            challenge.setStatus("active");
            challenge.setCreatedBy(user);
            challenge.setCommunity(community);
            challenge.setPoints(points);
            challenge.setTarget(target != null ? target : 1);
            challenge.setIsBinary("binary".equalsIgnoreCase(challengeMode));

            challengeDAO.save(challenge);
            response.put("success", true);
            response.put("message", "Challenge created successfully");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to create challenge: " + e.getMessage());
        }
        return response;
    }

    // --- Update Challenge ---
    public Map<String, Object> updateChallenge(Integer challengeId, String title, String description,
            String challengeType, LocalDateTime startDate, LocalDateTime endDate,
            String status, Integer points, Integer target, String challengeMode) {
        Map<String, Object> response = new HashMap<>();
        try {
            // Find challenge from DB
            Challenge challenge = challengeDAO.findById(challengeId)
                    .orElseThrow(() -> new RuntimeException("Challenge not found"));

            // Update accordingly
            if (title != null) {
                challenge.setTitle(title);
            }
            if (description != null) {
                challenge.setDescription(description);
            }
            if (challengeType != null) {
                challenge.setChallengeType(challengeType);
            }
            if (startDate != null) {
                challenge.setStartDate(startDate);
            }
            if (endDate != null) {
                challenge.setEndDate(endDate);
            }
            if (status != null) {
                challenge.setStatus(status);
            }
            if (points != null) {
                challenge.setPoints(points);
            }
            if (target != null) {
                challenge.setTarget(target);
            }
            if (challengeMode != null) {
                challenge.setIsBinary("binary".equalsIgnoreCase(challengeMode));
            }

            challengeDAO.save(challenge);
            response.put("success", true);
            response.put("message", "Challenge updated successfully");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to update challenge: " + e.getMessage());
        }
        return response;
    }

    // --- Delete Challenge ---
    public Map<String, Object> deleteChallenge(Integer challengeId) {
        Map<String, Object> response = new HashMap<>();
        try {
            // FInd challenge from DB
            Challenge challenge = challengeDAO.findById(challengeId)
                    .orElseThrow(() -> new RuntimeException("Challenge not found"));

            // Delete from DB
            challengeDAO.delete(challenge);

            response.put("success", true);
            response.put("message", "Challenge deleted successfully");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to delete challenge: " + e.getMessage());
        }
        return response;
    }

    // --- Search by title ---
    public List<Challenge> searchChallengesByTitle(String keyword, Integer communityId) {
        if (keyword == null || keyword.trim().isEmpty()) {
            // Return all challenges in the community, ordered by start date descending
            return challengeDAO.findByCommunityCommunityIdOrderByStartDateDesc(communityId);
        }
        return challengeDAO.findByTitleContainingIgnoreCaseAndCommunityCommunityIdOrderByStartDateDesc(
                keyword.trim(), communityId);
    }

    // --- Get challenge by ID ---
    public Optional<Challenge> getById(Integer challengeId) {
        return challengeDAO.findById(challengeId);
    }

    // --- Get latest challenges for a community ---
    public List<Challenge> getLatestChallenges(Integer communityId, int limit) {
        return challengeDAO
                .findByCommunityCommunityIdAndEndDateAfterOrderByStartDateDesc(communityId, LocalDateTime.now())
                .stream()
                .limit(Math.max(0, limit))
                .collect(Collectors.toList());
    }

    // --- Get recommended challenges ---
    public List<Challenge> getRecommendedChallenges(Integer userId, Integer communityId, int limit) {
        // Get user preferences
        List<Preference> preferences = userDAO.findById(userId)
                .map(User::getPreferences)
                .orElse(Collections.emptyList());

        // Find joined challenges
        Set<Integer> joinedChallengeIds = challengeHistoryDAO
                .findByUserUserIdOrderByAssignedDateDesc(userId)
                .stream()
                .map(h -> h.getChallenge().getChallengeId())
                .collect(Collectors.toSet());

        // Find all community challenge and remove joined challenges
        List<Challenge> allChallenges = challengeDAO
                .findByCommunityCommunityIdAndEndDateAfterOrderByStartDateDesc(communityId, LocalDateTime.now())
                .stream()
                .filter(c -> !joinedChallengeIds.contains(c.getChallengeId()))
                .collect(Collectors.toList());

        if (preferences.isEmpty()) {
            return allChallenges.stream()
                    .limit(Math.max(0, limit))
                    .collect(Collectors.toList());
        }

        // Get cleaned category names
        Set<String> preferredKeywords = preferences.stream()
                .map(Preference::getCategory)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        if (preferredKeywords.isEmpty()) {
            return allChallenges.stream()
                    .limit(Math.max(0, limit))
                    .collect(Collectors.toList());
        }

        // Separate preferred and other materials
        List<Challenge> preferredChallenges = new ArrayList<>();
        List<Challenge> otherChallenges = new ArrayList<>();

        // Check for keyword match
        for (Challenge challenge : allChallenges) {
            String combinedText = (challenge.getTitle() + " " + challenge.getDescription()).toLowerCase();
            boolean matches = preferredKeywords.stream().anyMatch(combinedText::contains);
            if (matches) {
                preferredChallenges.add(challenge); 
            }else {
                otherChallenges.add(challenge);
            }
        }

        List<Challenge> recommended = new ArrayList<>(preferredChallenges);
        recommended.addAll(otherChallenges);
        return recommended.stream()
            .limit(Math.max(0, limit))
            .collect(Collectors.toList());
    }

    // --- Get popular challenges ---
    public List<Challenge> getPopularChallenges(Integer communityId, int topN) {
        // Fetch challenges for a community
        return challengeDAO.findByCommunityCommunityIdAndEndDateAfterOrderByStartDateDesc(communityId, LocalDateTime.now()).stream()
                // Sort by number of participants descending
                .sorted((c1, c2) -> Integer.compare(
                    c2.getChallengeHistories().size(),
                    c1.getChallengeHistories().size()))
                .limit(Math.max(0, topN))
                .collect(Collectors.toList());
    }

    // --- Contribution chart for each challenge ---
    public List<ContributionDTO> getChallengeContributionChart(Integer challengeId) {
        // Find the challenge from DB
        Challenge challenge = challengeDAO.findById(challengeId)
                .orElseThrow(() -> new RuntimeException("Challenge not found"));

        // Get histories for a challenge
        List<ChallengeHistory> histories = challengeHistoryDAO.findByChallengeChallengeId(challengeId);

        // Remove those left participants
        List<ChallengeHistory> activeHistories = histories.stream()
                .filter(h -> !"LEFT".equalsIgnoreCase(h.getStatus()))
                .collect(Collectors.toList());

        // If binary challenge
        if (challenge.isBinary()) {
            return activeHistories.stream()
                    // Filter users who completed the challenge
                    .filter(h -> h.getProgress() > 0)
                    // Map to contribution DTO (All same rank and 0 percentage)
                    .map(h -> new ContributionDTO(1, h.getUser().getUserProfile().getUsername(), 0.0))
                    .collect(Collectors.toList());
        }

        // Calculate total progress
        int totalProgress = activeHistories.stream().mapToInt(ChallengeHistory::getProgress).sum();

        // If no progress
        if (totalProgress == 0) {
            // Return default contribution DTOs (All same rank and 0 percentage)
            return activeHistories.stream()
                    .map(h -> new ContributionDTO(1, h.getUser().getUserProfile().getUsername(), 0.0))
                    .collect(Collectors.toList());
        }

        // If has progress
        List<ContributionDTO> contributions = activeHistories.stream()
                .map(h -> new ContributionDTO(
                0, // initial rank, will set later
                h.getUser().getUserProfile().getUsername(), // username
                (double) h.getProgress() / totalProgress * 100 // contribution percent
        ))
                // Sort the list in descending order by contribution percent
                .sorted((a, b) -> Double.compare(b.getContributionPercent(), a.getContributionPercent()))
                .collect(Collectors.toList());

        int currentRank = 1;
        for (int i = 0; i < contributions.size(); i++) {
            // Check if their contribution percent is different from the previous participant, > 0.01
            // If different
            if (i > 0 && Math.abs(contributions.get(i).getContributionPercent()
                    - contributions.get(i - 1).getContributionPercent()) > 0.01) {
                // Update the rank 
                currentRank = i + 1;
            }
            contributions.get(i).setRank(currentRank);
        }

        return contributions;
    }
}
