package com.ecoapp.backend.service;

import com.ecoapp.backend.dao.CommunityDAO;
import com.ecoapp.backend.dao.GlobalNewsDAO;
import com.ecoapp.backend.dao.UserDAO;
import com.ecoapp.backend.dao.ViewingHistoryDAO;
import com.ecoapp.backend.entity.Community;
import com.ecoapp.backend.entity.GlobalNews;
import com.ecoapp.backend.entity.Preference;
import com.ecoapp.backend.entity.User;
import org.springframework.web.client.RestTemplate;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class GlobalNewsService {

    private final ViewingHistoryDAO viewingHistoryDAO;
    private final GlobalNewsDAO globalNewsDAO;
    private final UserDAO userDAO;
    private final CommunityDAO communityDAO;
    private final PreferenceService preferenceService;
    private final ViewingHistoryService viewingHistoryService;


    public GlobalNewsService(GlobalNewsDAO globalNewsDAO, UserDAO userDAO,ViewingHistoryDAO viewingHistoryDAO,CommunityDAO communityDAO, PreferenceService preferenceService, ViewingHistoryService viewingHistoryService) {
        this.globalNewsDAO = globalNewsDAO;
        this.userDAO = userDAO;
        this.viewingHistoryDAO = viewingHistoryDAO;
        this.communityDAO = communityDAO;
        this.preferenceService=preferenceService;
        this.viewingHistoryService=viewingHistoryService;
    }

    // --- Save a global news ---
    public Map<String, Object> saveNews(String title, String source, String contentUrl, String category,
            LocalDateTime publishedAt, Integer communityId) {
        Map<String, Object> response = new HashMap<>();

        try {
            GlobalNews news = new GlobalNews();
            Community community = communityDAO.findById(communityId).orElseThrow(() -> new RuntimeException("community not found"));
            news.setTitle(title);
            news.setSource(source);
            news.setContentUrl(contentUrl);
            news.setCategory(category);
            news.setCommunity(community);
            news.setPublishedAt(publishedAt != null ? publishedAt : LocalDateTime.now());
            news.setFetchedAt(LocalDateTime.now());

            globalNewsDAO.save(news);
            response.put("success", true);
            response.put("message", "news saved successfully");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to save news");
        }
        return response;
    }

    public List<GlobalNews> getAllNews() {
        return globalNewsDAO.findAll()
                .stream()
                .sorted((n1, n2) -> n2.getPublishedAt().compareTo(n1.getPublishedAt()))
                .toList();
    }

    // --- Search global news by keyword ---
    public List<GlobalNews> findNewsByKeyword(String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            return globalNewsDAO.findAll();
        }
        return globalNewsDAO.searchByKeyword(keyword.toLowerCase());
    }

    // --- Get news by ID ---
    public Optional<GlobalNews> getNewsById(Long id, Integer userId) {
        Optional<GlobalNews> newsOpt = globalNewsDAO.findById(id);

        newsOpt.ifPresent(news -> {
            if (userId != null) {
                preferenceService.recordPreference(userId, news.getCategory());
            }
        });

        return newsOpt;
    }


    // --- Get latest news with limit ---
    public List<GlobalNews> getLatestNews(Integer communityId, int limit) {
        return globalNewsDAO
                .findByCommunityCommunityIdOrderByPublishedAtDesc(communityId)
                .stream()
                .limit(Math.max(0, limit))
                .collect(Collectors.toList());
    }

    // --- Get recommended news for user ---
    public List<GlobalNews> getRecommendedNews(Integer userId, Integer communityId, int limit) {
        // Get user preferences
        List<Preference> preferences = userDAO.findById(userId)
                .map(User::getPreferences)
                .orElse(Collections.emptyList());

        // Fetch all news in the community
        List<GlobalNews> allGlobalNews = globalNewsDAO
                .findByCommunityCommunityIdOrderByPublishedAtDesc(communityId);

        if (preferences.isEmpty()) {
            return allGlobalNews.stream()
                    .limit(Math.max(0, limit))
                    .collect(Collectors.toList());
        }

        // Cleaned preference categories
        Set<String> preferredCategories = preferences.stream()
                .map(Preference::getCategory)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        if (preferredCategories.isEmpty()) {
            return allGlobalNews.stream()
                    .limit(Math.max(0, limit))
                    .collect(Collectors.toList());
        }

        // Separate preferred and other news
        List<GlobalNews> preferredNews = new ArrayList<>();
        List<GlobalNews> otherNews = new ArrayList<>();

        // Check for category match
        for (GlobalNews news : allGlobalNews) {
            String category = news.getCategory() != null ? news.getCategory().toLowerCase() : "";
            boolean matches = preferredCategories.stream().anyMatch(category::contains);
            if (matches) {
                preferredNews.add(news);
            } else {
                otherNews.add(news);
            }
        }

        List<GlobalNews> recommended = new ArrayList<>(preferredNews);
        recommended.addAll(otherNews);

        return recommended.stream()
                .limit(Math.max(0, limit))
                .collect(Collectors.toList());

    }

    // --- Get popular news in a community (recent only) ---
    public List<GlobalNews> getPopularNews(Integer communityId, int topN, int recentDays) {
        LocalDateTime fromDate = LocalDateTime.now().minusDays(recentDays);

        // Fetch news for community published recently
        List<GlobalNews> recentNews = globalNewsDAO.findByCommunityCommunityIdAndPublishedAtAfterOrderByPublishedAtDesc(
                communityId, fromDate
        );

        // Sort by number of views within recentNews
        return recentNews.stream()
                .sorted((n1, n2) -> Long.compare(
                    viewingHistoryDAO.countByItemId(n2.getNewsId()),
                    viewingHistoryDAO.countByItemId(n1.getNewsId())
                ))
                .limit(Math.max(0, topN))
                .collect(Collectors.toList());
    }

    // --- Auto fetch news from external API ---
    // --- Auto fetch news from external API ---
    public void fetchAndSaveNewsFromApi(String apiUrl, Integer communityId) {

        RestTemplate restTemplate = new RestTemplate();

        Map<String, Object> response = restTemplate.getForObject(apiUrl, Map.class);

        if (response == null || !response.containsKey("articles")) {
            return;
        }

        List<Map<String, Object>> articles =
                (List<Map<String, Object>>) response.get("articles");

        Community community = communityDAO.findById(communityId)
                .orElseThrow(() -> new RuntimeException("Community not found"));

        for (Map<String, Object> article : articles) {

            GlobalNews news = new GlobalNews();

            news.setTitle((String) article.get("title"));

            Map<String, Object> sourceMap =
                    (Map<String, Object>) article.get("source");
            if (sourceMap != null) {
                news.setSource((String) sourceMap.get("name"));
            }

            news.setContentUrl((String) article.get("url"));
            news.setCategory("Climate"); // default category
            news.setCommunity(community);

            news.setPublishedAt(LocalDateTime.now());
            news.setFetchedAt(LocalDateTime.now());

            globalNewsDAO.save(news);
        }
    }
    public void recordNewsView(Integer userId, Long newsId) {
        GlobalNews news = globalNewsDAO.findById(newsId)
                .orElseThrow(() -> new RuntimeException("News not found"));

        // Save viewing history (if not already done)
        viewingHistoryService.saveView(userId, "NEWS", newsId);

        // Update preference weight
        if (news.getCategory() != null) {
            preferenceService.increasePreferenceWeight(userId, news.getCategory());
        }
    }


}
