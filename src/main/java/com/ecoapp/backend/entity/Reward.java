package com.ecoapp.backend.entity;

import jakarta.persistence.*;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;

@Entity
@Table(name = "reward")
public class Reward {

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
    @Column(name = "reward_id")
    private Integer rewardId;

    private String name;
    private String description;

    @Column(name = "points_required")
    private Integer pointsRequired;

    @Column(name = "quantity_provided")
    private Integer quantityProvided;

    @Column(name = "quantity_left")
    private Integer quantityLeft;

    @Column(name = "is_active")
    private Boolean isActive;

    // Columns with Relationships (FK)
    @ManyToOne
    @JoinColumn(name = "created_by")
    @JsonBackReference
    private User createdBy;

    // Relationships
    @OneToMany(mappedBy = "reward")
    @JsonManagedReference
    private List<RedeemedReward> redeemedRewards;

    // Getters
    public Integer getRewardId() {
        return rewardId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Integer getPointsRequired() {
        return pointsRequired;
    }

    public Integer getQuantityProvided() {
        return quantityProvided;
    }

    public Integer getQuantityLeft() {
        return quantityLeft;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public List<RedeemedReward> getRedeemedRewards() {
        return redeemedRewards;
    }

    // Setters
    public void setRewardId(Integer rewardId) {
        this.rewardId = rewardId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setPointsRequired(Integer pointsRequired) {
        this.pointsRequired = pointsRequired;
    }

    public void setQuantityProvided(Integer quantityProvided) {
        this.quantityProvided = quantityProvided;
    }

    public void setQuantityLeft(Integer quantityLeft) {
        this.quantityLeft = quantityLeft;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public void setRedeemedRewards(List<RedeemedReward> redeemedRewards) {
        this.redeemedRewards = redeemedRewards;
    }
}
