package com.gymcentre.model;

import java.sql.Date;
import java.sql.Timestamp;

/**
 * Membership model representing a gymnast's membership period.
 * Maps to the 'memberships' table in the database.
 */
public class Membership {

    private int membershipId;
    private int gymnastId;
    private String membershipType;  // "Monthly", "Quarterly", "Annual"
    private Date startDate;
    private Date endDate;
    private String status;          // "Active", "Expired", "Cancelled"
    private double fee;
    private String notes;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Transient field for display
    private String gymnastName;

    public Membership() {}

    // Getters and setters
    public int getMembershipId() { return membershipId; }
    public void setMembershipId(int membershipId) { this.membershipId = membershipId; }

    public int getGymnastId() { return gymnastId; }
    public void setGymnastId(int gymnastId) { this.gymnastId = gymnastId; }

    public String getMembershipType() { return membershipType; }
    public void setMembershipType(String membershipType) { this.membershipType = membershipType; }

    public Date getStartDate() { return startDate; }
    public void setStartDate(Date startDate) { this.startDate = startDate; }

    public Date getEndDate() { return endDate; }
    public void setEndDate(Date endDate) { this.endDate = endDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public double getFee() { return fee; }
    public void setFee(double fee) { this.fee = fee; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    public String getGymnastName() { return gymnastName; }
    public void setGymnastName(String gymnastName) { this.gymnastName = gymnastName; }

    /**
     * Checks if the membership is expiring within the given number of days.
     */
    public boolean isExpiringSoon(int days) {
        if (endDate == null) return false;
        long diff = endDate.getTime() - System.currentTimeMillis();
        long daysLeft = diff / (1000 * 60 * 60 * 24);
        return daysLeft >= 0 && daysLeft <= days;
    }
}
