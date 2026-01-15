package com.ecoapp.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonManagedReference;

@Entity
@Table(name = "community")
public class Community {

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
    @Column(name = "community_id")
    private Integer communityId;

    private String name;
    private String description;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // Relationships
    @OneToMany(mappedBy = "community", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<CommunityMember> members;

    @OneToMany(mappedBy = "community", cascade = CascadeType.REMOVE)
    @JsonManagedReference
    private List<ForumPost> forumPosts;

    @OneToMany(mappedBy = "community", cascade = CascadeType.REMOVE)
    @JsonManagedReference
    private List<Challenge> challenges;

    @OneToMany(mappedBy = "community", cascade = CascadeType.REMOVE)
    @JsonManagedReference
    private List<LearningMaterial> learningMaterials;

    @OneToMany(mappedBy = "community", cascade = CascadeType.REMOVE)
    @JsonManagedReference
    private List<GlobalNews> globalNews;

    // Getters
    public Integer getCommunityId() {
        return communityId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<CommunityMember> getMembers() {
        return members;
    }

    public List<ForumPost> getForumPosts() {
        return forumPosts;
    }

    public List<Challenge> getChallenges() {
        return challenges;
    }

    public List<LearningMaterial> getLearningMaterials() {
        return learningMaterials;
    }

    public List<GlobalNews> getGlobalNews() {
        return globalNews;
    }

    // Setters
    public void setCommunityId(Integer communityId) {
        this.communityId = communityId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setMembers(List<CommunityMember> members) {
        this.members = members;
    }

    public void setForumPosts(List<ForumPost> forumPosts) {
        this.forumPosts = forumPosts;
    }

    public void setChallenges(List<Challenge> challenges) {
        this.challenges = challenges;
    }

    public void setLearningMaterials(List<LearningMaterial> learningMaterials) {
        this.learningMaterials = learningMaterials;
    }

    public void setGlobalNews(List<GlobalNews> globalNews) {
        this.globalNews = globalNews;
    }
}
