package com.gymcentre.dao;

import com.gymcentre.model.TrainingSession;
import com.gymcentre.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for TrainingSession entity.
 * Handles all database operations related to the training_sessions table.
 */
public class TrainingSessionDAO {

    private static final String BASE_SELECT =
            "SELECT ts.session_id, ts.group_id, ts.coach_id, ts.session_date, ts.start_time, " +
            "ts.end_time, ts.location, ts.status, ts.notes, " +
            "tg.group_name, CONCAT(c.first_name, ' ', c.last_name) AS coach_name " +
            "FROM training_sessions ts " +
            "LEFT JOIN training_groups tg ON ts.group_id = tg.group_id " +
            "LEFT JOIN coaches c ON ts.coach_id = c.coach_id";

    /**
     * Finds a training session by its ID, including group and coach names.
     *
     * @param sessionId the session ID to search for
     * @return the TrainingSession object if found, null otherwise
     */
    public static TrainingSession findById(int sessionId) {
        String sql = BASE_SELECT + " WHERE ts.session_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding training session by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Retrieves all training sessions with group and coach names.
     *
     * @return a list of all training sessions
     */
    public static List<TrainingSession> findAll() {
        List<TrainingSession> sessions = new ArrayList<>();
        String sql = BASE_SELECT + " ORDER BY ts.session_date DESC, ts.start_time";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                sessions.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding all training sessions: " + e.getMessage());
            e.printStackTrace();
        }
        return sessions;
    }

    /**
     * Retrieves upcoming training sessions (session_date >= today and status='Scheduled').
     *
     * @return a list of upcoming scheduled sessions
     */
    public static List<TrainingSession> findUpcoming() {
        List<TrainingSession> sessions = new ArrayList<>();
        String sql = BASE_SELECT + " WHERE ts.session_date >= CURDATE() AND ts.status = 'Scheduled' " +
                     "ORDER BY ts.session_date, ts.start_time";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                sessions.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding upcoming sessions: " + e.getMessage());
            e.printStackTrace();
        }
        return sessions;
    }

    /**
     * Finds training sessions on a specific date.
     *
     * @param date the date to search for
     * @return a list of sessions on the given date
     */
    public static List<TrainingSession> findByDate(java.sql.Date date) {
        List<TrainingSession> sessions = new ArrayList<>();
        String sql = BASE_SELECT + " WHERE ts.session_date = ? ORDER BY ts.start_time";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, date);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    sessions.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding sessions by date: " + e.getMessage());
            e.printStackTrace();
        }
        return sessions;
    }

    /**
     * Finds training sessions within a date range (inclusive).
     *
     * @param start the start date
     * @param end   the end date
     * @return a list of sessions within the date range
     */
    public static List<TrainingSession> findByDateRange(java.sql.Date start, java.sql.Date end) {
        List<TrainingSession> sessions = new ArrayList<>();
        String sql = BASE_SELECT + " WHERE ts.session_date BETWEEN ? AND ? ORDER BY ts.session_date, ts.start_time";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, start);
            ps.setDate(2, end);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    sessions.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding sessions by date range: " + e.getMessage());
            e.printStackTrace();
        }
        return sessions;
    }

    /**
     * Finds training sessions for a specific training group.
     *
     * @param groupId the training group ID
     * @return a list of sessions for the group
     */
    public static List<TrainingSession> findByGroupId(int groupId) {
        List<TrainingSession> sessions = new ArrayList<>();
        String sql = BASE_SELECT + " WHERE ts.group_id = ? ORDER BY ts.session_date DESC, ts.start_time";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, groupId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    sessions.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding sessions by group ID: " + e.getMessage());
            e.printStackTrace();
        }
        return sessions;
    }

    /**
     * Finds training sessions assigned to a specific coach.
     *
     * @param coachId the coach ID
     * @return a list of sessions for the coach
     */
    public static List<TrainingSession> findByCoachId(int coachId) {
        List<TrainingSession> sessions = new ArrayList<>();
        String sql = BASE_SELECT + " WHERE ts.coach_id = ? ORDER BY ts.session_date DESC, ts.start_time";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, coachId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    sessions.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding sessions by coach ID: " + e.getMessage());
            e.printStackTrace();
        }
        return sessions;
    }

    /**
     * Saves a new training session to the database.
     *
     * @param session the training session to save
     * @return true if the session was saved successfully
     */
    public static boolean save(TrainingSession session) {
        String sql = "INSERT INTO training_sessions (group_id, coach_id, session_date, start_time, " +
                     "end_time, location, status, notes) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, session.getGroupId());
            ps.setInt(2, session.getCoachId());
            ps.setDate(3, session.getSessionDate());
            ps.setTime(4, session.getStartTime());
            ps.setTime(5, session.getEndTime());
            ps.setString(6, session.getLocation());
            ps.setString(7, session.getStatus());
            ps.setString(8, session.getNotes());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        session.setSessionId(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error saving training session: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Updates an existing training session's details.
     *
     * @param session the training session with updated information
     * @return true if the session was updated successfully
     */
    public static boolean update(TrainingSession session) {
        String sql = "UPDATE training_sessions SET group_id = ?, coach_id = ?, session_date = ?, " +
                     "start_time = ?, end_time = ?, location = ?, status = ?, notes = ? WHERE session_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, session.getGroupId());
            ps.setInt(2, session.getCoachId());
            ps.setDate(3, session.getSessionDate());
            ps.setTime(4, session.getStartTime());
            ps.setTime(5, session.getEndTime());
            ps.setString(6, session.getLocation());
            ps.setString(7, session.getStatus());
            ps.setString(8, session.getNotes());
            ps.setInt(9, session.getSessionId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating training session: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Cancels a training session by setting its status to 'Cancelled'.
     *
     * @param sessionId the ID of the session to cancel
     * @return true if the session was cancelled successfully
     */
    public static boolean cancel(int sessionId) {
        String sql = "UPDATE training_sessions SET status = 'Cancelled' WHERE session_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sessionId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error cancelling training session: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Marks a training session as completed.
     *
     * @param sessionId the ID of the session to complete
     * @return true if the session was marked as completed
     */
    public static boolean complete(int sessionId) {
        String sql = "UPDATE training_sessions SET status = 'Completed' WHERE session_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sessionId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error completing training session: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Counts the number of upcoming scheduled sessions (session_date >= today).
     *
     * @return the count of upcoming sessions
     */
    public static int countUpcoming() {
        String sql = "SELECT COUNT(*) FROM training_sessions WHERE session_date >= CURDATE() AND status = 'Scheduled'";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting upcoming sessions: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Finds scheduling conflicts for a coach on a specific date and time range.
     * A conflict exists when another session for the same coach overlaps with the given time range.
     *
     * @param coachId          the coach ID to check for conflicts
     * @param date             the session date
     * @param startTime        the start time
     * @param endTime          the end time
     * @param excludeSessionId optional session ID to exclude (for editing); null to include all
     * @return a list of conflicting sessions
     */
    public static List<TrainingSession> findConflicts(int coachId, java.sql.Date date,
                                                       java.sql.Time startTime, java.sql.Time endTime,
                                                       Integer excludeSessionId) {
        List<TrainingSession> conflicts = new ArrayList<>();
        StringBuilder sb = new StringBuilder(BASE_SELECT);
        sb.append(" WHERE ts.coach_id = ? AND ts.session_date = ? AND ts.status != 'Cancelled'");
        sb.append(" AND ts.start_time < ? AND ts.end_time > ?");
        if (excludeSessionId != null) {
            sb.append(" AND ts.session_id != ?");
        }

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sb.toString())) {
            int idx = 1;
            ps.setInt(idx++, coachId);
            ps.setDate(idx++, date);
            ps.setTime(idx++, endTime);
            ps.setTime(idx++, startTime);
            if (excludeSessionId != null) {
                ps.setInt(idx, excludeSessionId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    conflicts.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding session conflicts: " + e.getMessage());
            e.printStackTrace();
        }
        return conflicts;
    }

    /**
     * Maps a ResultSet row to a TrainingSession object.
     *
     * @param rs the ResultSet positioned at the current row
     * @return a populated TrainingSession object
     * @throws SQLException if a database access error occurs
     */
    private static TrainingSession mapRow(ResultSet rs) throws SQLException {
        TrainingSession session = new TrainingSession();
        session.setSessionId(rs.getInt("session_id"));
        session.setGroupId(rs.getInt("group_id"));
        session.setCoachId(rs.getInt("coach_id"));
        session.setSessionDate(rs.getDate("session_date"));
        session.setStartTime(rs.getTime("start_time"));
        session.setEndTime(rs.getTime("end_time"));
        session.setLocation(rs.getString("location"));
        session.setStatus(rs.getString("status"));
        session.setNotes(rs.getString("notes"));
        session.setGroupName(rs.getString("group_name"));
        session.setCoachName(rs.getString("coach_name"));
        return session;
    }
}
