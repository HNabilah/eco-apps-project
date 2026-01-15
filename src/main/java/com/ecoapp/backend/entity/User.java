package com.ecoapp.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonManagedReference;

@Entity
@Table(name = "users")
public class User {

    /*
    ==========================================================================
                                    Columns
    ==========================================================================
    These are the basic attributes of the entity that directly map to columns in the database table.
    * Part of the table itself and do not reference other tables.

    Annotations used:
        @Id                    -> Marks the primary key of the entity
        @Column(name = "xxx")  -> Specifies the column name in the database table

    ==========================================================================
                    Columns with Relationships (Foreign Keys)
    ==========================================================================
    These are attributes that reference another table via a foreign key relationship.
    * Store an object reference (another entity) rather than a simple value.

    Annotations used:
        @ManyToOne                  -> Defines the relationship (e.g. many-to-one)
        @JoinColumn (name = "xxx")  -> Specifies the foreign key column name in this table

    ==========================================================================
                            Relationships
    ==========================================================================
    These are lists of things that belong to this entity, 
    where its Primary Key is used as Foreign Key in other table. 
        * For example, a Challenge (current table)can have many ChallengeHistory (other table) records.

    Annotations used:
        @OneToMany(mappedBy = "xxx")  -> Defines a relationship (e.g. one-to-many), 
                                         where "xxx" is the field in the related entity that points back to this entity.
    */

    // Columns
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Integer userId;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    private String role; // user/admin
    private String status;

    @Column(name = "joined_at")
    private LocalDateTime joinedAt;

    // Relationships
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private UserProfile userProfile;

    @OneToMany(mappedBy = "user", cascade = CascadeType.REMOVE)
    @JsonManagedReference
    private List<Preference> preferences;

    @OneToMany(mappedBy = "createdBy")
    @JsonManagedReference
    private List<Challenge> createdChallenges;

    @OneToMany(mappedBy = "user")
    @JsonManagedReference
    private List<ChallengeHistory> challengeHistories;

    @OneToMany(mappedBy = "user", cascade = CascadeType.REMOVE) 
    @JsonManagedReference
    private List<Bookmark> bookmarks;

    @OneToMany(mappedBy = "user")
    @JsonManagedReference
    private List<ViewingHistory> viewingHistories;

    @OneToMany(mappedBy = "user", cascade = CascadeType.REMOVE, orphanRemoval = true)
    @JsonManagedReference
    private List<CommunityMember> communityMemberships;

    @OneToMany(mappedBy = "user")
    @JsonManagedReference
    private List<RedeemedReward> redeemedRewards;

    @OneToMany(mappedBy = "user")
    @JsonManagedReference
    private List<Notification> notifications;

    @OneToMany(mappedBy = "user")
    @JsonManagedReference
    private List<ForumPost> forumPosts;

    @OneToMany(mappedBy = "user")
    @JsonManagedReference
    private List<ForumComment> forumComments;

    // Getters
    public Integer getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getRole() {
        return role;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public UserProfile getUserProfile() {
        return userProfile;
    }

    public List<Preference> getPreferences() {
        return preferences;
    }

    public List<Challenge> getCreatedChallenges() {
        return createdChallenges;
    }

    public List<ChallengeHistory> getChallengeHistories() {
        return challengeHistories;
    }

    public List<Bookmark> getBookmarks() {
        return bookmarks;
    }

    public List<ViewingHistory> getViewingHistories() {
        return viewingHistories;
    }

    public List<CommunityMember> getCommunityMemberships() {
        return communityMemberships;
    }

    public List<RedeemedReward> getRedeemedRewards() {
        return redeemedRewards;
    }

    public List<Notification> getNotifications() {
        return notifications;
    }

    public List<ForumPost> getForumPosts() {
        return forumPosts;
    }

    public List<ForumComment> getForumComments() {
        return forumComments;
    }

    // Setters
    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }

    public void setUserProfile(UserProfile userProfile) {
        this.userProfile = userProfile;
    }

    public void setPreferences(List<Preference> preferences) {
        this.preferences = preferences;
    }

    public void setCreatedChallenges(List<Challenge> createdChallenges) {
        this.createdChallenges = createdChallenges;
    }

    public void setChallengeHistories(List<ChallengeHistory> challengeHistories) {
        this.challengeHistories = challengeHistories;
    }

    public void setBookmarks(List<Bookmark> bookmarks) {
        this.bookmarks = bookmarks;
    }

    public void setViewingHistories(List<ViewingHistory> viewingHistories) {
        this.viewingHistories = viewingHistories;
    }

    public void setCommunityMemberships(List<CommunityMember> communityMemberships) {
        this.communityMemberships = communityMemberships;
    }

    public void setRedeemedRewards(List<RedeemedReward> redeemedRewards) {
        this.redeemedRewards = redeemedRewards;
    }

    public void setNotifications(List<Notification> notifications) {
        this.notifications = notifications;
    }

    public void setForumPosts(List<ForumPost> forumPosts) {
        this.forumPosts = forumPosts;
    }

    public void setForumComments(List<ForumComment> forumComments) {
        this.forumComments = forumComments;
    }
}