package com.ecoapp.backend.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.ecoapp.backend.dao.ChallengeDAO;
import com.ecoapp.backend.dao.CommunityDAO;
import com.ecoapp.backend.dao.CommunityMemberDAO;
import com.ecoapp.backend.dao.ForumPostDAO;
import com.ecoapp.backend.entity.Challenge;
import com.ecoapp.backend.entity.Community;
import com.ecoapp.backend.entity.CommunityMember;
import com.ecoapp.backend.entity.ForumPost;
import com.ecoapp.backend.entity.User;

@Service
public class CommunityService {

    private final CommunityDAO communityDAO;
    private final CommunityMemberDAO communityMemberDAO;
    private final ForumPostDAO forumPostDAO;
    private final ChallengeDAO challengeDAO;

    public CommunityService(CommunityDAO communityDAO, CommunityMemberDAO communityMemberDAO, ForumPostDAO forumPostDAO, ChallengeDAO challengeDAO) {
        this.communityDAO = communityDAO;
        this.communityMemberDAO = communityMemberDAO;
        this.forumPostDAO = forumPostDAO;
        this.challengeDAO = challengeDAO;
    }

    // --- Create Community ---
    public Map<String, Object> createCommunity(String name, String description) {
        Map<String, Object> response = new HashMap<>();

        try {
            Community community = new Community();
            community.setName(name);
            community.setDescription(description);
            community.setCreatedAt(LocalDateTime.now());

            communityDAO.save(community);

            response.put("success", true);
            response.put("message", "Community created");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to create community");
        }

        return response;
    }

    // --- Update Community ---
    public Map<String, Object> updateCommunity(Integer communityId, String name, String description) {
        Map<String, Object> response = new HashMap<>();

        try {
            // Find community from DB
            Community community = communityDAO.findById(communityId)
                    .orElseThrow(() -> new RuntimeException("Community not found"));

            if (name!=null) community.setName(name);
            if (description != null) community.setDescription(description);

            communityDAO.save(community);
            response.put("success", true);
            response.put("message", "Community updated");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }

        return response;
    }

    // --- Get Community By ID ---
    public Optional<Community> getById(Integer communityId) {
        return communityDAO.findById(communityId);
    }

    // --- Search Communities by Name ---
    public List<Community> searchByName(String keyword) {
        return communityDAO.findByNameContainingIgnoreCaseOrderByCreatedAtDesc(keyword);
    }

    // --- Get All Communities ---
    public List<Community> getAllCommunities() {
        return communityDAO.findAll();
    }

    // --- Delete Community ---
    public Map<String, Object> deleteCommunity(Integer communityId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Find community from DB
            Community community = communityDAO.findById(communityId)
                    .orElseThrow(() -> new RuntimeException("Community not found"));

            communityDAO.delete(community);
            response.put("success", true);
            response.put("message", "Community deleted");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }

        return response;
    }

    // --- Get members of a community ---
    public List<User> getCommunityMembers(Integer communityId) {
        List<CommunityMember> members = communityMemberDAO.findByCommunityCommunityIdOrderByJoinedAtDesc(communityId);
        return members.stream()
                .map(CommunityMember::getUser)
                .collect(Collectors.toList());
    }

    // --- Get forum post of a community ---
    public List<ForumPost> getForumPosts(Integer communityId) {
        return forumPostDAO
                .findByCommunityOrderByUpdatedOrCreated(communityId);
    }

    // --- Get active challenges of a community ---
    public List<Challenge> getActiveChallenges(Integer communityId) {
        return challengeDAO
                .findByCommunityCommunityIdAndEndDateAfterOrderByStartDateDesc(
                        communityId,
                        LocalDateTime.now()
                );
    }

    // --- Get past challenges of a community ---
    public List<Challenge> getPastChallenges(Integer communityId) {
        return challengeDAO
                .findByCommunityCommunityIdAndEndDateBeforeOrderByStartDateDesc(
                        communityId,
                        LocalDateTime.now()
                );
    }
}
