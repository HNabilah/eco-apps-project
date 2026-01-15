package com.ecoapp.backend.dto;

public class DailyActivityDetailDTO {

    private String day;

    private int newsViewed;
    private int materialsViewed;
    private int challengesCompleted;
    private int communitiesJoined;

    private int forumPostsCreated;
    private int forumCommentsPosted;

    public DailyActivityDetailDTO(String day) {
        this.day = day;
    }

    // Getters & Setters
    public String getDay() {
        return day;
    }

    public void setDay(String day) {
        this.day = day;
    }

    public int getNewsViewed() {
        return newsViewed;
    }

    public void setNewsViewed(int newsViewed) {
        this.newsViewed = newsViewed;
    }

    public int getMaterialsViewed() {
        return materialsViewed;
    }

    public void setMaterialsViewed(int materialsViewed) {
        this.materialsViewed = materialsViewed;
    }

    public int getChallengesCompleted() {
        return challengesCompleted;
    }

    public void setChallengesCompleted(int challengesCompleted) {
        this.challengesCompleted = challengesCompleted;
    }

    public int getCommunitiesJoined() {
        return communitiesJoined;
    }

    public void setCommunitiesJoined(int communitiesJoined) {
        this.communitiesJoined = communitiesJoined;
    }

    public int getForumPostsCreated() {
        return forumPostsCreated;
    }

    public void setForumPostsCreated(int forumPostsCreated) {
        this.forumPostsCreated = forumPostsCreated;
    }

    public int getForumCommentsPosted() {
        return forumCommentsPosted;
    }

    public void setForumCommentsPosted(int forumCommentsPosted) {
        this.forumCommentsPosted = forumCommentsPosted;
    }
    
}

