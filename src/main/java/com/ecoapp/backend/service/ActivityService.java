package com.ecoapp.backend.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.ecoapp.backend.dao.ChallengeHistoryDAO;
import com.ecoapp.backend.dao.CommunityMemberDAO;
import com.ecoapp.backend.dao.ForumCommentDAO;
import com.ecoapp.backend.dao.ForumPostDAO;
import com.ecoapp.backend.dao.ViewingHistoryDAO;
import com.ecoapp.backend.dto.DailyActivityDetailDTO;

@Service
public class ActivityService {

    private final ViewingHistoryDAO viewingHistoryDAO;
    private final ChallengeHistoryDAO challengeHistoryDAO;
    private final CommunityMemberDAO communityMemberDAO;
    private final ForumPostDAO forumPostDAO;
    private final ForumCommentDAO forumCommentDAO;

    public ActivityService(
            ViewingHistoryDAO viewingHistoryDAO,
            ChallengeHistoryDAO challengeHistoryDAO,
            CommunityMemberDAO communityMemberDAO,
            ForumPostDAO forumPostDAO,
            ForumCommentDAO forumCommentDAO
    ){
        this.viewingHistoryDAO = viewingHistoryDAO;
        this.challengeHistoryDAO = challengeHistoryDAO;
        this.communityMemberDAO = communityMemberDAO;
        this.forumPostDAO = forumPostDAO;
        this.forumCommentDAO = forumCommentDAO;
    }


// Sample output of getWeeklyActivityDetails(userId):
// [
//   DailyActivityDetailDTO{day='Mon', newsViewed=3, materialsViewed=2, challengesCompleted=1, communitiesJoined=0, forumPostsCreated=1, forumCommentsPosted=2},
//   DailyActivityDetailDTO{day='Tue', newsViewed=0, materialsViewed=1, challengesCompleted=0, communitiesJoined=1, forumPostsCreated=0, forumCommentsPosted=1},
//   DailyActivityDetailDTO{day='Wed', newsViewed=2, materialsViewed=0, challengesCompleted=2, communitiesJoined=0, forumPostsCreated=0, forumCommentsPosted=0},
//   DailyActivityDetailDTO{day='Thu', newsViewed=1, materialsViewed=2, challengesCompleted=0, communitiesJoined=1, forumPostsCreated=1, forumCommentsPosted=0},
//   DailyActivityDetailDTO{day='Fri', newsViewed=0, materialsViewed=0, challengesCompleted=1, communitiesJoined=0, forumPostsCreated=0, forumCommentsPosted=1},
//   DailyActivityDetailDTO{day='Sat', newsViewed=1, materialsViewed=1, challengesCompleted=0, communitiesJoined=0, forumPostsCreated=1, forumCommentsPosted=0},
//   DailyActivityDetailDTO{day='Sun', newsViewed=0, materialsViewed=0, challengesCompleted=0, communitiesJoined=0, forumPostsCreated=0, forumCommentsPosted=0}
// ]


    public List<DailyActivityDetailDTO> getWeeklyActivityDetails(Integer userId) {

        // The first day in a week is Monday
        LocalDate startOfWeek = LocalDate.now().with(DayOfWeek.MONDAY);
        // Monday start
        LocalDateTime start = startOfWeek.atStartOfDay();
        // Next Monday end
        LocalDateTime end = start.plusDays(7);

        Map<Integer, DailyActivityDetailDTO> map = initWeekMap();

        // --- Views ---
        viewingHistoryDAO.countWeeklyViewsWithType(userId, start, end)
                .forEach(row -> {
                    int day = ((Number) row[0]).intValue();
                    String type = (String) row[1];
                    int count = ((Number) row[2]).intValue();

                    DailyActivityDetailDTO dto = map.get(day);
                    if (dto != null) {
                        if ("GLOBAL_NEWS".equalsIgnoreCase(type)) {
                            dto.setNewsViewed(count);
                        } else if ("LEARNING_MATERIAL".equalsIgnoreCase(type)) {
                            dto.setMaterialsViewed(count);
                        }
                    }
                });

        // --- Challenges ---
        challengeHistoryDAO.countWeeklyCompletedChallenges(userId, start, end)
                .forEach(row -> {
                    DailyActivityDetailDTO dto = map.get(((Number) row[0]).intValue());
                    if (dto != null) {
                        dto.setChallengesCompleted(((Number) row[1]).intValue());
                    }
                });

        // --- Communities ---
        communityMemberDAO.countWeeklyJoinedCommunities(userId, start, end)
                .forEach(row -> {
                    DailyActivityDetailDTO dto = map.get(((Number) row[0]).intValue());
                    if (dto != null) {
                        dto.setCommunitiesJoined(((Number) row[1]).intValue());
                    }
                });

        // --- Forum posts ---
        forumPostDAO.countWeeklyForumPosts(userId, start, end)
                .forEach(row -> {
                    DailyActivityDetailDTO dto = map.get(((Number) row[0]).intValue());
                    if (dto != null) {
                        dto.setForumPostsCreated(((Number) row[1]).intValue());
                    }
                });

        // --- Forum comments ---
        forumCommentDAO.countWeeklyForumComments(userId, start, end)
                .forEach(row -> {
                    DailyActivityDetailDTO dto = map.get(((Number) row[0]).intValue());
                    if (dto != null) {
                        dto.setForumCommentsPosted(((Number) row[1]).intValue());
                    }
                });

        return new ArrayList<>(map.values());
    }

    private Map<Integer, DailyActivityDetailDTO> initWeekMap() {
        Map<Integer, DailyActivityDetailDTO> map = new LinkedHashMap<>();

        map.put(2, new DailyActivityDetailDTO("Mon"));
        map.put(3, new DailyActivityDetailDTO("Tue"));
        map.put(4, new DailyActivityDetailDTO("Wed"));
        map.put(5, new DailyActivityDetailDTO("Thu"));
        map.put(6, new DailyActivityDetailDTO("Fri"));
        map.put(7, new DailyActivityDetailDTO("Sat"));
        map.put(1, new DailyActivityDetailDTO("Sun"));

        return map;
    }
}
