package com.ecoapp.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonBackReference;

@Entity
@Table(name = "redeemed_reward")
public class RedeemedReward {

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
    @Column(name = "redemption_id")
    private Long redemptionId;

    @Column(name = "redeemed_at")
    private LocalDateTime redeemedAt;

    private String status;

    // Columns with Relationships (FK)
    @ManyToOne
    @JoinColumn(name = "reward_id")
    @JsonBackReference
    private Reward reward;

    @ManyToOne
    @JoinColumn(name = "user_id")
    @JsonBackReference
    private User user;

    // Getters
    public Long getRedemptionId() {
        return redemptionId;
    }

    public Reward getReward() {
        return reward;
    }

    public User getUser() {
        return user;
    }

    public LocalDateTime getRedeemedAt() {
        return redeemedAt;
    }

    public String getStatus() {
        return status;
    }

    // Setters 
    public void setRedemptionId(Long redemptionId) {
        this.redemptionId = redemptionId;
    }

    public void setReward(Reward reward) {
        this.reward = reward;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setRedeemedAt(LocalDateTime redeemedAt) {
        this.redeemedAt = redeemedAt;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
