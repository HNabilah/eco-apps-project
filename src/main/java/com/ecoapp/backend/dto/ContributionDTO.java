package com.ecoapp.backend.dto;

public class ContributionDTO {
    private int rank;
    private String username;
    private double contributionPercent;

    public ContributionDTO(int rank, String username, double contributionPercent) {
        this.rank = rank;
        this.username = username;
        this.contributionPercent = contributionPercent;
    }

    // Getters and setters
    public int getRank() { return rank; }
    public void setRank(int rank) { this.rank = rank; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public double getContributionPercent() { return contributionPercent; }
    public void setContributionPercent(double contributionPercent) { this.contributionPercent = contributionPercent; }
}

