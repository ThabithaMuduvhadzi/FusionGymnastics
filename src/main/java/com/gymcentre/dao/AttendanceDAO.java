package com.gymcentre.dao;

import com.gymcentre.model.Attendance;
import com.gymcentre.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object for Attendance entity.
 * Handles all database operations related to the attendance table.
 */
public class AttendanceDAO {

    /**
     * Finds an attendance record by its ID.
     *
     * @param attendanceId the attendance ID to search for
     * @return the Attendance object if found, null otherwise
     */
    public static Attendance findById(int attendanceId) {
        String sql = "SELECT a.attendance_id, a.session_id, a.gymnast_id, a.status, a.recorded_by, " +
                     "a.recorded_at, a.notes, " +
                     "CONCAT(g.first_name, ' ', g.last_name) AS gymnast_name, " +
                     "CONCAT(ts.session_date, ' ', ts.start_time, '-', ts.end_time) AS session_info, " +
                     "u.full_name AS recorder_name " +
                     "FROM attendance a " +
                     "LEFT JOIN gymnasts g ON a.gymnast_id = g.gymnast_id " +
                     "LEFT JOIN training_sessions ts ON a.session_id = ts.session_id " +
                     "LEFT JOIN users u ON a.recorded_by = u.user_id " +
                     "WHERE a.attendance_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, attendanceId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding attendance by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Finds all attendance records for a specific session, including gymnast names.
     *
     * @param sessionId the session ID
     * @return a list of attendance records for the session
     */
    public static List<Attendance> findBySessionId(int sessionId) {
        List<Attendance> records = new ArrayList<>();
        String sql = "SELECT a.attendance_id, a.session_id, a.gymnast_id, a.status, a.recorded_by, " +
                     "a.recorded_at, a.notes, " +
                     "CONCAT(g.first_name, ' ', g.last_name) AS gymnast_name, " +
                     "CONCAT(ts.session_date, ' ', ts.start_time, '-', ts.end_time) AS session_info, " +
                     "u.full_name AS recorder_name " +
                     "FROM attendance a " +
                     "LEFT JOIN gymnasts g ON a.gymnast_id = g.gymnast_id " +
                     "LEFT JOIN training_sessions ts ON a.session_id = ts.session_id " +
                     "LEFT JOIN users u ON a.recorded_by = u.user_id " +
                     "WHERE a.session_id = ? ORDER BY g.last_name, g.first_name";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    records.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding attendance by session ID: " + e.getMessage());
            e.printStackTrace();
        }
        return records;
    }

    /**
     * Saves or updates an attendance record using INSERT ... ON DUPLICATE KEY UPDATE.
     * Assumes a unique key on (session_id, gymnast_id).
     *
     * @param attendance the attendance record to save
     * @return true if the record was saved/updated successfully
     */
    public static boolean save(Attendance attendance) {
        String sql = "INSERT INTO attendance (session_id, gymnast_id, status, recorded_by, notes) " +
                     "VALUES (?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE status = VALUES(status), recorded_by = VALUES(recorded_by), " +
                     "recorded_at = CURRENT_TIMESTAMP, notes = VALUES(notes)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, attendance.getSessionId());
            ps.setInt(2, attendance.getGymnastId());
            ps.setString(3, attendance.getStatus());
            ps.setInt(4, attendance.getRecordedBy());
            ps.setString(5, attendance.getNotes());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        attendance.setAttendanceId(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error saving attendance: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Saves attendance for multiple gymnasts at once using a transaction.
     *
     * @param sessionId        the session ID
     * @param gymnastStatusMap a map of gymnast ID to attendance status (e.g., "Present", "Absent")
     * @param recordedBy       the user ID of the recorder
     * @return true if all attendance records were saved successfully
     */
    public static boolean saveBatch(int sessionId, Map<Integer, String> gymnastStatusMap, int recordedBy) {
        String sql = "INSERT INTO attendance (session_id, gymnast_id, status, recorded_by) " +
                     "VALUES (?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE status = VALUES(status), recorded_by = VALUES(recorded_by), " +
                     "recorded_at = CURRENT_TIMESTAMP";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DatabaseUtil.getConnection();
            conn.setAutoCommit(false);
            ps = conn.prepareStatement(sql);

            for (Map.Entry<Integer, String> entry : gymnastStatusMap.entrySet()) {
                ps.setInt(1, sessionId);
                ps.setInt(2, entry.getKey());
                ps.setString(3, entry.getValue());
                ps.setInt(4, recordedBy);
                ps.addBatch();
            }

            int[] results = ps.executeBatch();
            conn.commit();

            // Check that all rows were affected
            for (int result : results) {
                if (result == Statement.EXECUTE_FAILED) {
                    return false;
                }
            }
            return true;
        } catch (SQLException e) {
            System.err.println("Error saving batch attendance: " + e.getMessage());
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    System.err.println("Error rolling back transaction: " + rollbackEx.getMessage());
                }
            }
        } finally {
            DatabaseUtil.closeQuietly(ps);
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    System.err.println("Error resetting auto-commit: " + e.getMessage());
                }
            }
            DatabaseUtil.closeConnection(conn);
        }
        return false;
    }

    /**
     * Finds all attendance records for a specific gymnast, with session info.
     *
     * @param gymnastId the gymnast ID
     * @return a list of attendance records for the gymnast
     */
    public static List<Attendance> findByGymnastId(int gymnastId) {
        List<Attendance> records = new ArrayList<>();
        String sql = "SELECT a.attendance_id, a.session_id, a.gymnast_id, a.status, a.recorded_by, " +
                     "a.recorded_at, a.notes, " +
                     "CONCAT(g.first_name, ' ', g.last_name) AS gymnast_name, " +
                     "CONCAT(ts.session_date, ' ', ts.start_time, '-', ts.end_time) AS session_info, " +
                     "u.full_name AS recorder_name " +
                     "FROM attendance a " +
                     "LEFT JOIN gymnasts g ON a.gymnast_id = g.gymnast_id " +
                     "LEFT JOIN training_sessions ts ON a.session_id = ts.session_id " +
                     "LEFT JOIN users u ON a.recorded_by = u.user_id " +
                     "WHERE a.gymnast_id = ? ORDER BY ts.session_date DESC, ts.start_time DESC";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, gymnastId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    records.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding attendance by gymnast ID: " + e.getMessage());
            e.printStackTrace();
        }
        return records;
    }

    /**
     * Gets an attendance summary for a session (count by status).
     *
     * @param sessionId the session ID
     * @return a map of status to count (e.g., {"Present": 10, "Absent": 2})
     */
    public static Map<String, Integer> getAttendanceSummary(int sessionId) {
        Map<String, Integer> summary = new HashMap<>();
        String sql = "SELECT status, COUNT(*) AS count FROM attendance WHERE session_id = ? GROUP BY status";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    summary.put(rs.getString("status"), rs.getInt("count"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting attendance summary: " + e.getMessage());
            e.printStackTrace();
        }
        return summary;
    }

    /**
     * Gets the overall attendance rate across all records (percentage of 'Present').
     *
     * @return the attendance rate as a percentage (0.0 - 100.0)
     */
    public static double getOverallAttendanceRate() {
        String sql = "SELECT " +
                     "COUNT(CASE WHEN status = 'Present' THEN 1 END) AS present_count, " +
                     "COUNT(*) AS total_count " +
                     "FROM attendance";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int total = rs.getInt("total_count");
                if (total > 0) {
                    int present = rs.getInt("present_count");
                    return (present * 100.0) / total;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting overall attendance rate: " + e.getMessage());
            e.printStackTrace();
        }
        return 0.0;
    }

    /**
     * Gets the attendance rate for a specific gymnast.
     *
     * @param gymnastId the gymnast ID
     * @return the attendance rate as a percentage (0.0 - 100.0)
     */
    public static double getGymnastAttendanceRate(int gymnastId) {
        String sql = "SELECT " +
                     "COUNT(CASE WHEN status = 'Present' THEN 1 END) AS present_count, " +
                     "COUNT(*) AS total_count " +
                     "FROM attendance WHERE gymnast_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, gymnastId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int total = rs.getInt("total_count");
                    if (total > 0) {
                        int present = rs.getInt("present_count");
                        return (present * 100.0) / total;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting gymnast attendance rate: " + e.getMessage());
            e.printStackTrace();
        }
        return 0.0;
    }

    /**
     * Gets the attendance rate for all sessions of a specific training group.
     *
     * @param groupId the training group ID
     * @return the attendance rate as a percentage (0.0 - 100.0)
     */
    public static double getGroupAttendanceRate(int groupId) {
        String sql = "SELECT " +
                     "COUNT(CASE WHEN a.status = 'Present' THEN 1 END) AS present_count, " +
                     "COUNT(*) AS total_count " +
                     "FROM attendance a " +
                     "INNER JOIN training_sessions ts ON a.session_id = ts.session_id " +
                     "WHERE ts.group_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, groupId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int total = rs.getInt("total_count");
                    if (total > 0) {
                        int present = rs.getInt("present_count");
                        return (present * 100.0) / total;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting group attendance rate: " + e.getMessage());
            e.printStackTrace();
        }
        return 0.0;
    }

    /**
     * Counts the number of gymnasts marked as present today.
     *
     * @return the count of present gymnasts today
     */
    public static int countPresentToday() {
        String sql = "SELECT COUNT(*) FROM attendance a " +
                     "INNER JOIN training_sessions ts ON a.session_id = ts.session_id " +
                     "WHERE ts.session_date = CURDATE() AND a.status = 'Present'";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting present today: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Finds attendance records for sessions assigned to a specific coach.
     *
     * @param coachId the coach ID
     * @return a list of attendance records for the coach's sessions
     */
    public static List<Attendance> findByCoachSessions(int coachId) {
        List<Attendance> records = new ArrayList<>();
        String sql = "SELECT a.attendance_id, a.session_id, a.gymnast_id, a.status, a.recorded_by, " +
                     "a.recorded_at, a.notes, " +
                     "CONCAT(g.first_name, ' ', g.last_name) AS gymnast_name, " +
                     "CONCAT(ts.session_date, ' ', ts.start_time, '-', ts.end_time) AS session_info, " +
                     "u.full_name AS recorder_name " +
                     "FROM attendance a " +
                     "INNER JOIN training_sessions ts ON a.session_id = ts.session_id " +
                     "LEFT JOIN gymnasts g ON a.gymnast_id = g.gymnast_id " +
                     "LEFT JOIN users u ON a.recorded_by = u.user_id " +
                     "WHERE ts.coach_id = ? ORDER BY ts.session_date DESC, ts.start_time DESC";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, coachId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    records.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding attendance by coach sessions: " + e.getMessage());
            e.printStackTrace();
        }
        return records;
    }

    /**
     * Maps a ResultSet row to an Attendance object.
     *
     * @param rs the ResultSet positioned at the current row
     * @return a populated Attendance object
     * @throws SQLException if a database access error occurs
     */
    private static Attendance mapRow(ResultSet rs) throws SQLException {
        Attendance attendance = new Attendance();
        attendance.setAttendanceId(rs.getInt("attendance_id"));
        attendance.setSessionId(rs.getInt("session_id"));
        attendance.setGymnastId(rs.getInt("gymnast_id"));
        attendance.setStatus(rs.getString("status"));
        attendance.setRecordedBy(rs.getInt("recorded_by"));
        attendance.setRecordedAt(rs.getTimestamp("recorded_at"));
        attendance.setNotes(rs.getString("notes"));
        attendance.setGymnastName(rs.getString("gymnast_name"));
        attendance.setSessionInfo(rs.getString("session_info"));
        attendance.setRecorderName(rs.getString("recorder_name"));
        return attendance;
    }
}
