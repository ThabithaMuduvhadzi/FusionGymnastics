package com.gymcentre.model;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;

/**
 * TrainingSession model representing a scheduled training session.
 * Maps to the 'training_sessions' table in the database.
 */
public class TrainingSession {

    private int sessionId;
    private int groupId;
    private Integer coachId;
    private Date sessionDate;
    private Time startTime;
    private Time endTime;
    private String location;
    private String status;      // "Scheduled", "Completed", "Cancelled"
    private String notes;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Transient fields for display purposes
    private String groupName;
    private String coachName;

    public TrainingSession() {}

    // Getters and setters
    public int getSessionId() { return sessionId; }
    public void setSessionId(int sessionId) { this.sessionId = sessionId; }

    public int getGroupId() { return groupId; }
    public void setGroupId(int groupId) { this.groupId = groupId; }

    public Integer getCoachId() { return coachId; }
    public void setCoachId(Integer coachId) { this.coachId = coachId; }

    public Date getSessionDate() { return sessionDate; }
    public void setSessionDate(Date sessionDate) { this.sessionDate = sessionDate; }

    public Time getStartTime() { return startTime; }
    public void setStartTime(Time startTime) { this.startTime = startTime; }

    public Time getEndTime() { return endTime; }
    public void setEndTime(Time endTime) { this.endTime = endTime; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }

    public String getCoachName() { return coachName; }
    public void setCoachName(String coachName) { this.coachName = coachName; }
}
