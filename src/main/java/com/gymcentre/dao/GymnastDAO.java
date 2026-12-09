package com.gymcentre.dao;

import com.gymcentre.model.Gymnast;
import com.gymcentre.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Gymnast entity.
 * Handles all database operations related to the gymnasts table.
 */
public class GymnastDAO {

    /**
     * Finds a gymnast by their ID.
     *
     * @param gymnastId the gymnast ID to search for
     * @return the Gymnast object if found, null otherwise
     */
    public static Gymnast findById(int gymnastId) {
        String sql = "SELECT gymnast_id, first_name, last_name, date_of_birth, gender, email, phone, " +
                     "address, emergency_contact_name, emergency_contact_phone, skill_level, " +
                     "enrollment_date, is_active, notes FROM gymnasts WHERE gymnast_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, gymnastId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding gymnast by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Retrieves all gymnasts from the database.
     *
     * @return a list of all gymnasts
     */
    public static List<Gymnast> findAll() {
        List<Gymnast> gymnasts = new ArrayList<>();
        String sql = "SELECT gymnast_id, first_name, last_name, date_of_birth, gender, email, phone, " +
                     "address, emergency_contact_name, emergency_contact_phone, skill_level, " +
                     "enrollment_date, is_active, notes FROM gymnasts ORDER BY last_name, first_name";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                gymnasts.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding all gymnasts: " + e.getMessage());
            e.printStackTrace();
        }
        return gymnasts;
    }

    /**
     * Retrieves all active gymnasts.
     *
     * @return a list of active gymnasts
     */
    public static List<Gymnast> findActive() {
        List<Gymnast> gymnasts = new ArrayList<>();
        String sql = "SELECT gymnast_id, first_name, last_name, date_of_birth, gender, email, phone, " +
                     "address, emergency_contact_name, emergency_contact_phone, skill_level, " +
                     "enrollment_date, is_active, notes FROM gymnasts WHERE is_active = TRUE " +
                     "ORDER BY last_name, first_name";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                gymnasts.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding active gymnasts: " + e.getMessage());
            e.printStackTrace();
        }
        return gymnasts;
    }

    /**
     * Saves a new gymnast to the database.
     *
     * @param gymnast the gymnast to save
     * @return true if the gymnast was saved successfully
     */
    public static boolean save(Gymnast gymnast) {
        String sql = "INSERT INTO gymnasts (first_name, last_name, date_of_birth, gender, email, phone, " +
                     "address, emergency_contact_name, emergency_contact_phone, skill_level, " +
                     "enrollment_date, is_active, notes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, gymnast.getFirstName());
            ps.setString(2, gymnast.getLastName());
            ps.setDate(3, gymnast.getDateOfBirth());
            ps.setString(4, gymnast.getGender());
            ps.setString(5, gymnast.getEmail());
            ps.setString(6, gymnast.getPhone());
            ps.setString(7, gymnast.getAddress());
            ps.setString(8, gymnast.getEmergencyContactName());
            ps.setString(9, gymnast.getEmergencyContactPhone());
            ps.setString(10, gymnast.getSkillLevel());
            ps.setDate(11, gymnast.getEnrollmentDate());
            ps.setBoolean(12, gymnast.isActive());
            ps.setString(13, gymnast.getNotes());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        gymnast.setGymnastId(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error saving gymnast: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Updates an existing gymnast's details.
     *
     * @param gymnast the gymnast with updated information
     * @return true if the gymnast was updated successfully
     */
    public static boolean update(Gymnast gymnast) {
        String sql = "UPDATE gymnasts SET first_name = ?, last_name = ?, date_of_birth = ?, gender = ?, " +
                     "email = ?, phone = ?, address = ?, emergency_contact_name = ?, " +
                     "emergency_contact_phone = ?, skill_level = ?, enrollment_date = ?, " +
                     "is_active = ?, notes = ? WHERE gymnast_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, gymnast.getFirstName());
            ps.setString(2, gymnast.getLastName());
            ps.setDate(3, gymnast.getDateOfBirth());
            ps.setString(4, gymnast.getGender());
            ps.setString(5, gymnast.getEmail());
            ps.setString(6, gymnast.getPhone());
            ps.setString(7, gymnast.getAddress());
            ps.setString(8, gymnast.getEmergencyContactName());
            ps.setString(9, gymnast.getEmergencyContactPhone());
            ps.setString(10, gymnast.getSkillLevel());
            ps.setDate(11, gymnast.getEnrollmentDate());
            ps.setBoolean(12, gymnast.isActive());
            ps.setString(13, gymnast.getNotes());
            ps.setInt(14, gymnast.getGymnastId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating gymnast: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Deactivates a gymnast by setting is_active to false.
     *
     * @param gymnastId the ID of the gymnast to deactivate
     * @return true if the gymnast was deactivated successfully
     */
    public static boolean deactivate(int gymnastId) {
        String sql = "UPDATE gymnasts SET is_active = FALSE WHERE gymnast_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, gymnastId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deactivating gymnast: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Counts the total number of gymnasts.
     *
     * @return the total gymnast count
     */
    public static int countAll() {
        String sql = "SELECT COUNT(*) FROM gymnasts";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting gymnasts: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Counts the number of active gymnasts.
     *
     * @return the active gymnast count
     */
    public static int countActive() {
        String sql = "SELECT COUNT(*) FROM gymnasts WHERE is_active = TRUE";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting active gymnasts: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Finds all gymnasts assigned to a specific training group.
     *
     * @param groupId the training group ID
     * @return a list of gymnasts in the group
     */
    public static List<Gymnast> findByGroupId(int groupId) {
        List<Gymnast> gymnasts = new ArrayList<>();
        String sql = "SELECT g.gymnast_id, g.first_name, g.last_name, g.date_of_birth, g.gender, g.email, " +
                     "g.phone, g.address, g.emergency_contact_name, g.emergency_contact_phone, " +
                     "g.skill_level, g.enrollment_date, g.is_active, g.notes " +
                     "FROM gymnasts g INNER JOIN group_gymnasts gg ON g.gymnast_id = gg.gymnast_id " +
                     "WHERE gg.group_id = ? ORDER BY g.last_name, g.first_name";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, groupId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    gymnasts.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding gymnasts by group ID: " + e.getMessage());
            e.printStackTrace();
        }
        return gymnasts;
    }

    /**
     * Finds active gymnasts that are NOT already assigned to a specific group.
     *
     * @param groupId the training group ID
     * @return a list of gymnasts not in the group
     */
    public static List<Gymnast> findNotInGroup(int groupId) {
        List<Gymnast> gymnasts = new ArrayList<>();
        String sql = "SELECT g.gymnast_id, g.first_name, g.last_name, g.date_of_birth, g.gender, g.email, " +
                     "g.phone, g.address, g.emergency_contact_name, g.emergency_contact_phone, " +
                     "g.skill_level, g.enrollment_date, g.is_active, g.notes " +
                     "FROM gymnasts g WHERE g.is_active = TRUE AND g.gymnast_id NOT IN " +
                     "(SELECT gg.gymnast_id FROM group_gymnasts gg WHERE gg.group_id = ?) " +
                     "ORDER BY g.last_name, g.first_name";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, groupId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    gymnasts.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding gymnasts not in group: " + e.getMessage());
            e.printStackTrace();
        }
        return gymnasts;
    }

    /**
     * Searches for gymnasts by keyword (matches first name, last name, email, or skill level).
     *
     * @param keyword the search keyword
     * @return a list of matching gymnasts
     */
    public static List<Gymnast> search(String keyword) {
        List<Gymnast> gymnasts = new ArrayList<>();
        String sql = "SELECT gymnast_id, first_name, last_name, date_of_birth, gender, email, phone, " +
                     "address, emergency_contact_name, emergency_contact_phone, skill_level, " +
                     "enrollment_date, is_active, notes FROM gymnasts " +
                     "WHERE first_name LIKE ? OR last_name LIKE ? OR email LIKE ? OR skill_level LIKE ? " +
                     "ORDER BY last_name, first_name";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    gymnasts.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error searching gymnasts: " + e.getMessage());
            e.printStackTrace();
        }
        return gymnasts;
    }

    /**
     * Finds all gymnasts with a specific skill level.
     *
     * @param level the skill level to filter by
     * @return a list of gymnasts with the given skill level
     */
    public static List<Gymnast> findBySkillLevel(String level) {
        List<Gymnast> gymnasts = new ArrayList<>();
        String sql = "SELECT gymnast_id, first_name, last_name, date_of_birth, gender, email, phone, " +
                     "address, emergency_contact_name, emergency_contact_phone, skill_level, " +
                     "enrollment_date, is_active, notes FROM gymnasts WHERE skill_level = ? " +
                     "ORDER BY last_name, first_name";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, level);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    gymnasts.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding gymnasts by skill level: " + e.getMessage());
            e.printStackTrace();
        }
        return gymnasts;
    }

    /**
     * Counts the number of gymnasts enrolled in a specific month of a given year.
     *
     * @param year  the year
     * @param month the month (1-12)
     * @return the count of gymnasts enrolled in that month
     */
    public static int countByMonth(int year, int month) {
        String sql = "SELECT COUNT(*) FROM gymnasts WHERE YEAR(enrollment_date) = ? AND MONTH(enrollment_date) = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, year);
            ps.setInt(2, month);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error counting gymnasts by month: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Gets monthly registration counts for a given year.
     * Returns a list of int arrays where each array contains [month, count].
     *
     * @param year the year to get registrations for
     * @return a list of [month, count] arrays for each month of the year
     */
    public static List<int[]> getMonthlyRegistrations(int year) {
        List<int[]> registrations = new ArrayList<>();
        String sql = "SELECT MONTH(enrollment_date) AS month, COUNT(*) AS count " +
                     "FROM gymnasts WHERE YEAR(enrollment_date) = ? " +
                     "GROUP BY MONTH(enrollment_date) ORDER BY month";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, year);
            try (ResultSet rs = ps.executeQuery()) {
                // Initialize all 12 months with zero counts
                int[] monthlyCounts = new int[12];
                while (rs.next()) {
                    int month = rs.getInt("month");
                    int count = rs.getInt("count");
                    monthlyCounts[month - 1] = count;
                }
                for (int i = 0; i < 12; i++) {
                    registrations.add(new int[]{i + 1, monthlyCounts[i]});
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting monthly registrations: " + e.getMessage());
            e.printStackTrace();
        }
        return registrations;
    }

    /**
     * Maps a ResultSet row to a Gymnast object.
     *
     * @param rs the ResultSet positioned at the current row
     * @return a populated Gymnast object
     * @throws SQLException if a database access error occurs
     */
    private static Gymnast mapRow(ResultSet rs) throws SQLException {
        Gymnast gymnast = new Gymnast();
        gymnast.setGymnastId(rs.getInt("gymnast_id"));
        gymnast.setFirstName(rs.getString("first_name"));
        gymnast.setLastName(rs.getString("last_name"));
        gymnast.setDateOfBirth(rs.getDate("date_of_birth"));
        gymnast.setGender(rs.getString("gender"));
        gymnast.setEmail(rs.getString("email"));
        gymnast.setPhone(rs.getString("phone"));
        gymnast.setAddress(rs.getString("address"));
        gymnast.setEmergencyContactName(rs.getString("emergency_contact_name"));
        gymnast.setEmergencyContactPhone(rs.getString("emergency_contact_phone"));
        gymnast.setSkillLevel(rs.getString("skill_level"));
        gymnast.setEnrollmentDate(rs.getDate("enrollment_date"));
        gymnast.setActive(rs.getBoolean("is_active"));
        gymnast.setNotes(rs.getString("notes"));
        return gymnast;
    }
}
