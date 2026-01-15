package com.ecoapp.backend.entity;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "learning_material")
public class LearningMaterial {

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
    @Column(name = "material_id")
    private Integer materialId;

    private String title;
    private String type;
    private String contentUrl;
    private String category;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    // Columns with Relationships (FK)
    @ManyToOne
    @JoinColumn(name = "created_by")
    @JsonBackReference
    private User createdBy;

    @ManyToOne
    @JoinColumn(name = "community_id")
    @JsonBackReference
    private Community community;

    // Relationships 
    @OneToMany(mappedBy = "material")
    @JsonManagedReference
    private List<Bookmark> bookmarks;

    // Getters
    public Integer getMaterialId() {
        return materialId;
    }

    public String getTitle() {
        return title;
    }

    public String getType() {
        return type;
    }

    public String getContentUrl() {
        return contentUrl;
    }

    public String getCategory() {
        return category;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public List<Bookmark> getBookmarks() {
        return bookmarks;
    }

    public Community getCommunity() {
        return community;
    }

    // Setters
    public void setMaterialId(Integer materialId) {
        this.materialId = materialId;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setContentUrl(String contentUrl) {
        this.contentUrl = contentUrl;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public void setPublishedAt(LocalDateTime publishedAt) {
        this.publishedAt = publishedAt;
    }

    public void setBookmarks(List<Bookmark> bookmarks) {
        this.bookmarks = bookmarks;
    }

    public void setCommunity(Community community) {
        this.community = community;
    }
}
