package com.gymcentre.model;

import java.sql.Date;
import java.sql.Timestamp;

/**
 * Coach model representing a gymnastics coach.
 * Maps to the 'coaches' table in the database.
 */
public class Coach {

    private int coachId;
    private Integer userId;         // Linked user account (nullable)
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String specialization;
    private Date dateOfBirth;
    private Date hireDate;
    private boolean active;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Transient field: linked username (not stored in coaches table)
    private String username;

    public Coach() {}

    // Getters and setters
    public int getCoachId() { return coachId; }
    public void setCoachId(int coachId) { this.coachId = coachId; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public Date getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(Date dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public Date getHireDate() { return hireDate; }
    public void setHireDate(Date hireDate) { this.hireDate = hireDate; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    /**
     * Returns the full name of the coach.
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }
}
