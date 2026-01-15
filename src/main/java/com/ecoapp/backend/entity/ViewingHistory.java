package com.ecoapp.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonBackReference;

@Entity
@Table(name = "viewing_history")
public class ViewingHistory {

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
    @Column(name = "history_id")
    private Long historyId;

    @Column(name = "item_type")
    private String itemType; // Learning Material / Global News

    @Column(name = "item_id")
    private Long itemId;

    @Column(name = "viewed_at")
    private LocalDateTime viewedAt;

    private Integer progress;

    // Columns with Relationships (FK)
    @ManyToOne
    @JoinColumn(name = "user_id")
    @JsonBackReference
    private User user;

    // Getters
    public Long getHistoryId() {
        return historyId;
    }

    public User getUser() {
        return user;
    }

    public String getItemType() {
        return itemType;
    }

    public Long getItemId() {
        return itemId;
    }

    public LocalDateTime getViewedAt() {
        return viewedAt;
    }

    public Integer getProgress() {
        return progress;
    }

    // Setters
    public void setHistoryId(Long historyId) {
        this.historyId = historyId;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setItemType(String itemType) {
        this.itemType = itemType;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }

    public void setViewedAt(LocalDateTime viewedAt) {
        this.viewedAt = viewedAt;
    }

    public void setProgress(Integer progress) {
        this.progress = progress;
    }
}
