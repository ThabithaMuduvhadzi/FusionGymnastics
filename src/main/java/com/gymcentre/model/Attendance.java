package com.gymcentre.model;

import java.sql.Timestamp;

/**
 * Attendance model representing a gymnast's attendance record for a session.
 * Maps to the 'attendance' table in the database.
 */
public class Attendance {

    private int attendanceId;
    private int sessionId;
    private int gymnastId;
    private String status;      // "Present" or "Absent"
    private Integer recordedBy; // user_id of the person who recorded
    private Timestamp recordedAt;
    private String notes;

    // Transient fields for display
    private String gymnastName;
    private String sessionInfo;
    private String recorderName;

    public Attendance() {}

    // Getters and setters
    public int getAttendanceId() { return attendanceId; }
    public void setAttendanceId(int attendanceId) { this.attendanceId = attendanceId; }

    public int getSessionId() { return sessionId; }
    public void setSessionId(int sessionId) { this.sessionId = sessionId; }

    public int getGymnastId() { return gymnastId; }
    public void setGymnastId(int gymnastId) { this.gymnastId = gymnastId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getRecordedBy() { return recordedBy; }
    public void setRecordedBy(Integer recordedBy) { this.recordedBy = recordedBy; }

    public Timestamp getRecordedAt() { return recordedAt; }
    public void setRecordedAt(Timestamp recordedAt) { this.recordedAt = recordedAt; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getGymnastName() { return gymnastName; }
    public void setGymnastName(String gymnastName) { this.gymnastName = gymnastName; }

    public String getSessionInfo() { return sessionInfo; }
    public void setSessionInfo(String sessionInfo) { this.sessionInfo = sessionInfo; }

    public String getRecorderName() { return recorderName; }
    public void setRecorderName(String recorderName) { this.recorderName = recorderName; }
}
