package com.ecoapp.backend.dto;

public class AchievementDTO {

    private String code;
    private String title;
    private String description;
    private boolean unlocked;
    private int current;
    private int target;

    public AchievementDTO(String code, String title, String description,
                          boolean unlocked, int current, int target) {
        this.code = code;
        this.title = title;
        this.description = description;
        this.unlocked = unlocked;
        this.current = current;
        this.target = target;
    }

    // Getters & Setters
    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isUnlocked() {
        return unlocked;
    }

    public void setUnlocked(boolean unlocked) {
        this.unlocked = unlocked;
    }

    public int getCurrent() {
        return current;
    }

    public void setCurrent(int current) {
        this.current = current;
    }

    public int getTarget() {
        return target;
    }

    public void setTarget(int target) {
        this.target = target;
    }

    
}
