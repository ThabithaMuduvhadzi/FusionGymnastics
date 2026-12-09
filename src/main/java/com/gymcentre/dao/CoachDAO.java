package com.gymcentre.dao;

import com.gymcentre.model.Coach;
import com.gymcentre.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Coach entity.
 * Handles all database operations related to the coaches table.
 */
public class CoachDAO {

    /**
     * Finds a coach by their coach ID.
     *
     * @param coachId the coach ID to search for
     * @return the Coach object if found, null otherwise
     */
    public static Coach findById(int coachId) {
        String sql = "SELECT c.coach_id, c.user_id, c.first_name, c.last_name, c.email, c.phone, " +
                     "c.specialization, c.date_of_birth, c.hire_date, c.is_active, u.username " +
                     "FROM coaches c LEFT JOIN users u ON c.user_id = u.user_id WHERE c.coach_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, coachId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding coach by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Finds a coach by their associated user ID.
     *
     * @param userId the user ID to search for
     * @return the Coach object if found, null otherwise
     */
    public static Coach findByUserId(int userId) {
        String sql = "SELECT c.coach_id, c.user_id, c.first_name, c.last_name, c.email, c.phone, " +
                     "c.specialization, c.date_of_birth, c.hire_date, c.is_active, u.username " +
                     "FROM coaches c LEFT JOIN users u ON c.user_id = u.user_id WHERE c.user_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding coach by user ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Retrieves all coaches from the database, joined with users table for username.
     *
     * @return a list of all coaches
     */
    public static List<Coach> findAll() {
        List<Coach> coaches = new ArrayList<>();
        String sql = "SELECT c.coach_id, c.user_id, c.first_name, c.last_name, c.email, c.phone, " +
                     "c.specialization, c.date_of_birth, c.hire_date, c.is_active, u.username " +
                     "FROM coaches c LEFT JOIN users u ON c.user_id = u.user_id ORDER BY c.last_name, c.first_name";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                coaches.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding all coaches: " + e.getMessage());
            e.printStackTrace();
        }
        return coaches;
    }

    /**
     * Retrieves all active coaches.
     *
     * @return a list of active coaches
     */
    public static List<Coach> findActive() {
        List<Coach> coaches = new ArrayList<>();
        String sql = "SELECT c.coach_id, c.user_id, c.first_name, c.last_name, c.email, c.phone, " +
                     "c.specialization, c.date_of_birth, c.hire_date, c.is_active, u.username " +
                     "FROM coaches c LEFT JOIN users u ON c.user_id = u.user_id " +
                     "WHERE c.is_active = TRUE ORDER BY c.last_name, c.first_name";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                coaches.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding active coaches: " + e.getMessage());
            e.printStackTrace();
        }
        return coaches;
    }

    /**
     * Saves a new coach to the database.
     *
     * @param coach the coach to save
     * @return true if the coach was saved successfully
     */
    public static boolean save(Coach coach) {
        String sql = "INSERT INTO coaches (user_id, first_name, last_name, email, phone, specialization, " +
                     "date_of_birth, hire_date, is_active) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, coach.getUserId());
            ps.setString(2, coach.getFirstName());
            ps.setString(3, coach.getLastName());
            ps.setString(4, coach.getEmail());
            ps.setString(5, coach.getPhone());
            ps.setString(6, coach.getSpecialization());
            ps.setDate(7, coach.getDateOfBirth());
            ps.setDate(8, coach.getHireDate());
            ps.setBoolean(9, coach.isActive());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        coach.setCoachId(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error saving coach: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Updates an existing coach's details.
     *
     * @param coach the coach with updated information
     * @return true if the coach was updated successfully
     */
    public static boolean update(Coach coach) {
        String sql = "UPDATE coaches SET first_name = ?, last_name = ?, email = ?, phone = ?, " +
                     "specialization = ?, date_of_birth = ?, hire_date = ?, is_active = ? WHERE coach_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, coach.getFirstName());
            ps.setString(2, coach.getLastName());
            ps.setString(3, coach.getEmail());
            ps.setString(4, coach.getPhone());
            ps.setString(5, coach.getSpecialization());
            ps.setDate(6, coach.getDateOfBirth());
            ps.setDate(7, coach.getHireDate());
            ps.setBoolean(8, coach.isActive());
            ps.setInt(9, coach.getCoachId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating coach: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Deactivates a coach by setting is_active to false.
     *
     * @param coachId the ID of the coach to deactivate
     * @return true if the coach was deactivated successfully
     */
    public static boolean deactivate(int coachId) {
        String sql = "UPDATE coaches SET is_active = FALSE WHERE coach_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, coachId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deactivating coach: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Counts the total number of coaches.
     *
     * @return the total coach count
     */
    public static int countAll() {
        String sql = "SELECT COUNT(*) FROM coaches";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting coaches: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Counts the number of active coaches.
     *
     * @return the active coach count
     */
    public static int countActive() {
        String sql = "SELECT COUNT(*) FROM coaches WHERE is_active = TRUE";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting active coaches: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Finds all coaches assigned to a specific training group.
     *
     * @param groupId the training group ID
     * @return a list of coaches assigned to the group
     */
    public static List<Coach> findByGroupId(int groupId) {
        List<Coach> coaches = new ArrayList<>();
        String sql = "SELECT c.coach_id, c.user_id, c.first_name, c.last_name, c.email, c.phone, " +
                     "c.specialization, c.date_of_birth, c.hire_date, c.is_active, u.username " +
                     "FROM coaches c LEFT JOIN users u ON c.user_id = u.user_id " +
                     "INNER JOIN group_coaches gc ON c.coach_id = gc.coach_id " +
                     "WHERE gc.group_id = ? ORDER BY c.last_name, c.first_name";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, groupId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    coaches.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding coaches by group ID: " + e.getMessage());
            e.printStackTrace();
        }
        return coaches;
    }

    /**
     * Searches for coaches by keyword (matches first name, last name, email, or specialization).
     *
     * @param keyword the search keyword
     * @return a list of matching coaches
     */
    public static List<Coach> search(String keyword) {
        List<Coach> coaches = new ArrayList<>();
        String sql = "SELECT c.coach_id, c.user_id, c.first_name, c.last_name, c.email, c.phone, " +
                     "c.specialization, c.date_of_birth, c.hire_date, c.is_active, u.username " +
                     "FROM coaches c LEFT JOIN users u ON c.user_id = u.user_id " +
                     "WHERE c.first_name LIKE ? OR c.last_name LIKE ? OR c.email LIKE ? OR c.specialization LIKE ? " +
                     "ORDER BY c.last_name, c.first_name";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    coaches.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error searching coaches: " + e.getMessage());
            e.printStackTrace();
        }
        return coaches;
    }

    /**
     * Maps a ResultSet row to a Coach object.
     *
     * @param rs the ResultSet positioned at the current row
     * @return a populated Coach object
     * @throws SQLException if a database access error occurs
     */
    private static Coach mapRow(ResultSet rs) throws SQLException {
        Coach coach = new Coach();
        coach.setCoachId(rs.getInt("coach_id"));
        coach.setUserId(rs.getInt("user_id"));
        coach.setFirstName(rs.getString("first_name"));
        coach.setLastName(rs.getString("last_name"));
        coach.setEmail(rs.getString("email"));
        coach.setPhone(rs.getString("phone"));
        coach.setSpecialization(rs.getString("specialization"));
        coach.setDateOfBirth(rs.getDate("date_of_birth"));
        coach.setHireDate(rs.getDate("hire_date"));
        coach.setActive(rs.getBoolean("is_active"));
        coach.setUsername(rs.getString("username"));
        return coach;
    }
}
