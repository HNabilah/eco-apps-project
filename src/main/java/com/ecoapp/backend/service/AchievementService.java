package com.ecoapp.backend.service;

import org.springframework.stereotype.Service;

import com.ecoapp.backend.dao.ChallengeHistoryDAO;
import com.ecoapp.backend.dao.CommunityMemberDAO;
import com.ecoapp.backend.dto.AchievementDTO;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class AchievementService {

    private final ChallengeHistoryDAO challengeHistoryDAO;
    private final CommunityMemberDAO communityMemberDAO;

    public AchievementService(
            ChallengeHistoryDAO challengeHistoryDAO,
            CommunityMemberDAO communityMemberDAO) {
        this.challengeHistoryDAO = challengeHistoryDAO;
        this.communityMemberDAO = communityMemberDAO;
    }

// Sample output of getUserAchievements(userId):
// [
//   AchievementDTO{
//     code='A1',
//     title='Daily Starter',
//     description='Complete 1 daily challenge',
//     unlocked=true,        // completedDaily >= 1
//     current=2,
//     target=1
//   },
//   AchievementDTO{
//     code='A2',
//     title='Community Contributor',
//     description='Complete 10 community challenges',
//     unlocked=true,        // completedCommunity >= 10
//     current=15,
//     target=10
//   },
//   AchievementDTO{
//     code='A3',
//     title='Community Champion',
//     description='Complete 20 community challenges',
//     unlocked=false,       // completedCommunity < 20
//     current=15,
//     target=20
//   },
//   AchievementDTO{
//     code='A4',
//     title='Social Explorer',
//     description='Join 3 communities',
//     unlocked=false,       // joinedCommunities < 3
//     current=2,
//     target=3
//   }
// ]

    public List<AchievementDTO> getUserAchievements(Integer userId) {

        // --- counts ---
        int completedDaily = challengeHistoryDAO
                .countCompletedByUserAndChallengeType(userId, "individual");

        int completedCommunity = challengeHistoryDAO
                .countCompletedByUserAndChallengeType(userId, "community");

        int joinedCommunities = communityMemberDAO
                .countByUserUserId(userId);

        List<AchievementDTO> achievements = new ArrayList<>();

        // Hardcoded achievement typesoded achievement types
        achievements.add(new AchievementDTO(
                "A1",
                "Daily Starter",
                "Complete 1 daily challenge",
                completedDaily >= 1,
                completedDaily,
                1
        ));

        achievements.add(new AchievementDTO(
                "A2",
                "Community Contributor",
                "Complete 10 community challenges",
                completedCommunity >= 10,
                completedCommunity,
                10
        ));

        achievements.add(new AchievementDTO(
                "A3",
                "Community Champion",
                "Complete 20 community challenges",
                completedCommunity >= 20,
                completedCommunity,
                20
        ));

        achievements.add(new AchievementDTO(
                "A4",
                "Social Explorer",
                "Join 3 communities",
                joinedCommunities >= 3,
                joinedCommunities,
                3
        ));

        // --- Sort: unlocked first, then by progress percentage ---
        achievements.sort(
                Comparator
                        .comparing(AchievementDTO::isUnlocked).reversed()
                        .thenComparing(a
                                -> (double) a.getCurrent() / a.getTarget(),
                                Comparator.reverseOrder()
                        )
        );

        return achievements;
    }
}
