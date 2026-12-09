package com.gymcentre.model;

import java.sql.Timestamp;

/**
 * TrainingGroup model representing a training group at the centre.
 * Maps to the 'training_groups' table in the database.
 */
public class TrainingGroup {

    private int groupId;
    private String groupName;
    private String description;
    private String skillLevel;
    private int maxCapacity;
    private boolean active;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Transient fields (computed, not stored directly)
    private int currentSize;    // Number of gymnasts currently assigned
    private int coachCount;     // Number of coaches assigned

    public TrainingGroup() {}

    // Getters and setters
    public int getGroupId() { return groupId; }
    public void setGroupId(int groupId) { this.groupId = groupId; }

    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getSkillLevel() { return skillLevel; }
    public void setSkillLevel(String skillLevel) { this.skillLevel = skillLevel; }

    public int getMaxCapacity() { return maxCapacity; }
    public void setMaxCapacity(int maxCapacity) { this.maxCapacity = maxCapacity; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    public int getCurrentSize() { return currentSize; }
    public void setCurrentSize(int currentSize) { this.currentSize = currentSize; }

    public int getCoachCount() { return coachCount; }
    public void setCoachCount(int coachCount) { this.coachCount = coachCount; }

    /**
     * Checks if the group has reached its maximum capacity.
     */
    public boolean isFull() {
        return currentSize >= maxCapacity;
    }
}
