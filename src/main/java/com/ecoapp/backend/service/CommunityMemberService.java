package com.ecoapp.backend.service;

import com.ecoapp.backend.dao.CommunityMemberDAO;
import com.ecoapp.backend.dao.CommunityDAO;
import com.ecoapp.backend.dao.UserDAO;
import com.ecoapp.backend.entity.CommunityMember;
import com.ecoapp.backend.entity.Community;
import com.ecoapp.backend.entity.User;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CommunityMemberService {

    private final CommunityMemberDAO communityMemberDAO;
    private final CommunityDAO communityDAO;
    private final UserDAO userDAO;

    public CommunityMemberService(CommunityMemberDAO communityMemberDAO, CommunityDAO communityDAO, UserDAO userDAO) {
        this.communityMemberDAO = communityMemberDAO;
        this.communityDAO = communityDAO;
        this.userDAO = userDAO;
    }

    // --- Join Community ---
    public Map<String, Object> joinCommunity(Integer userId, Integer communityId) {
        Map<String, Object> response = new HashMap<>();

        // Check if joined
        if (communityMemberDAO.findByCommunityCommunityIdAndUserUserId(communityId, userId).isPresent()) {
            response.put("success", false);
            response.put("message", "Already a member");
            return response;
        }

        try {
            CommunityMember member = new CommunityMember();
            User user = userDAO.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            Community community = communityDAO.findById(communityId)
                    .orElseThrow(() -> new RuntimeException("Community not found"));
            
            member.setUser(user);
            member.setCommunity(community);
            member.setJoinedAt(LocalDateTime.now());
            communityMemberDAO.save(member);
            
            response.put("success", true);
            response.put("message", "Successfully joined the community");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to join the community");
        }
        return response;
    }
    
    // --- Get user joined communities ---
     public List<Community> getUserJoinedCommunities(Integer userId) {
        List<CommunityMember> memberships = communityMemberDAO.findByUserUserId(userId);
        return memberships.stream()
                .map(CommunityMember::getCommunity) // extract community
                .collect(Collectors.toList());
    }

    // --- Leave Community ---
    public Map<String, Object> leaveCommunity(Integer userId, Integer communityId) {
        Map<String, Object> response = new HashMap<>();
        try {
            // Find the existing membership
            CommunityMember member = communityMemberDAO
                    .findByCommunityCommunityIdAndUserUserId(communityId, userId)
                    .orElseThrow(() -> new RuntimeException("Membership not found"));

            // Delete the membership
            communityMemberDAO.delete(member);

            response.put("success", true);
            response.put("message", "Successfully left the community");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

}
