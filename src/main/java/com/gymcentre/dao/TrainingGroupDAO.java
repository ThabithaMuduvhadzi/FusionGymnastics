package com.gymcentre.dao;

import com.gymcentre.model.Gymnast;
import com.gymcentre.model.TrainingGroup;
import com.gymcentre.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for TrainingGroup entity.
 * Handles all database operations related to the training_groups, group_gymnasts,
 * and group_coaches tables.
 */
public class TrainingGroupDAO {

    /**
     * Finds a training group by its ID, including currentSize and coachCount via subqueries.
     *
     * @param groupId the group ID to search for
     * @return the TrainingGroup object if found, null otherwise
     */
    public static TrainingGroup findById(int groupId) {
        String sql = "SELECT tg.group_id, tg.group_name, tg.description, tg.skill_level, " +
                     "tg.max_capacity, tg.is_active, " +
                     "(SELECT COUNT(*) FROM group_gymnasts gg WHERE gg.group_id = tg.group_id) AS current_size, " +
                     "(SELECT COUNT(*) FROM group_coaches gc WHERE gc.group_id = tg.group_id) AS coach_count " +
                     "FROM training_groups tg WHERE tg.group_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, groupId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding training group by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Retrieves all training groups, including currentSize and coachCount.
     *
     * @return a list of all training groups
     */
    public static List<TrainingGroup> findAll() {
        List<TrainingGroup> groups = new ArrayList<>();
        String sql = "SELECT tg.group_id, tg.group_name, tg.description, tg.skill_level, " +
                     "tg.max_capacity, tg.is_active, " +
                     "(SELECT COUNT(*) FROM group_gymnasts gg WHERE gg.group_id = tg.group_id) AS current_size, " +
                     "(SELECT COUNT(*) FROM group_coaches gc WHERE gc.group_id = tg.group_id) AS coach_count " +
                     "FROM training_groups tg ORDER BY tg.group_name";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                groups.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding all training groups: " + e.getMessage());
            e.printStackTrace();
        }
        return groups;
    }

    /**
     * Retrieves all active training groups.
     *
     * @return a list of active training groups
     */
    public static List<TrainingGroup> findActive() {
        List<TrainingGroup> groups = new ArrayList<>();
        String sql = "SELECT tg.group_id, tg.group_name, tg.description, tg.skill_level, " +
                     "tg.max_capacity, tg.is_active, " +
                     "(SELECT COUNT(*) FROM group_gymnasts gg WHERE gg.group_id = tg.group_id) AS current_size, " +
                     "(SELECT COUNT(*) FROM group_coaches gc WHERE gc.group_id = tg.group_id) AS coach_count " +
                     "FROM training_groups tg WHERE tg.is_active = TRUE ORDER BY tg.group_name";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                groups.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding active training groups: " + e.getMessage());
            e.printStackTrace();
        }
        return groups;
    }

    /**
     * Saves a new training group to the database.
     *
     * @param group the training group to save
     * @return true if the group was saved successfully
     */
    public static boolean save(TrainingGroup group) {
        String sql = "INSERT INTO training_groups (group_name, description, skill_level, max_capacity, is_active) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, group.getGroupName());
            ps.setString(2, group.getDescription());
            ps.setString(3, group.getSkillLevel());
            ps.setInt(4, group.getMaxCapacity());
            ps.setBoolean(5, group.isActive());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        group.setGroupId(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error saving training group: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Updates an existing training group's details.
     *
     * @param group the training group with updated information
     * @return true if the group was updated successfully
     */
    public static boolean update(TrainingGroup group) {
        String sql = "UPDATE training_groups SET group_name = ?, description = ?, skill_level = ?, " +
                     "max_capacity = ?, is_active = ? WHERE group_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, group.getGroupName());
            ps.setString(2, group.getDescription());
            ps.setString(3, group.getSkillLevel());
            ps.setInt(4, group.getMaxCapacity());
            ps.setBoolean(5, group.isActive());
            ps.setInt(6, group.getGroupId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating training group: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Deactivates a training group by setting is_active to false.
     *
     * @param groupId the ID of the group to deactivate
     * @return true if the group was deactivated successfully
     */
    public static boolean deactivate(int groupId) {
        String sql = "UPDATE training_groups SET is_active = FALSE WHERE group_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, groupId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deactivating training group: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Counts the total number of training groups.
     *
     * @return the total group count
     */
    public static int countAll() {
        String sql = "SELECT COUNT(*) FROM training_groups";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting training groups: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Counts the number of active training groups.
     *
     * @return the active group count
     */
    public static int countActive() {
        String sql = "SELECT COUNT(*) FROM training_groups WHERE is_active = TRUE";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting active training groups: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Adds a gymnast to a training group.
     *
     * @param groupId   the training group ID
     * @param gymnastId the gymnast ID to add
     * @return true if the gymnast was added successfully
     */
    public static boolean addGymnast(int groupId, int gymnastId) {
        String sql = "INSERT INTO group_gymnasts (group_id, gymnast_id) VALUES (?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, groupId);
            ps.setInt(2, gymnastId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error adding gymnast to group: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Removes a gymnast from a training group.
     *
     * @param groupId   the training group ID
     * @param gymnastId the gymnast ID to remove
     * @return true if the gymnast was removed successfully
     */
    public static boolean removeGymnast(int groupId, int gymnastId) {
        String sql = "DELETE FROM group_gymnasts WHERE group_id = ? AND gymnast_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, groupId);
            ps.setInt(2, gymnastId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error removing gymnast from group: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Adds a coach to a training group.
     *
     * @param groupId the training group ID
     * @param coachId the coach ID to add
     * @return true if the coach was added successfully
     */
    public static boolean addCoach(int groupId, int coachId) {
        String sql = "INSERT INTO group_coaches (group_id, coach_id) VALUES (?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, groupId);
            ps.setInt(2, coachId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error adding coach to group: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Removes a coach from a training group.
     *
     * @param groupId the training group ID
     * @param coachId the coach ID to remove
     * @return true if the coach was removed successfully
     */
    public static boolean removeCoach(int groupId, int coachId) {
        String sql = "DELETE FROM group_coaches WHERE group_id = ? AND coach_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, groupId);
            ps.setInt(2, coachId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error removing coach from group: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Gets the number of gymnasts in a specific training group.
     *
     * @param groupId the training group ID
     * @return the count of gymnasts in the group
     */
    public static int getGymnastCount(int groupId) {
        String sql = "SELECT COUNT(*) FROM group_gymnasts WHERE group_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, groupId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting gymnast count for group: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Finds all training groups where a specific coach is assigned.
     *
     * @param coachId the coach ID
     * @return a list of training groups assigned to the coach
     */
    public static List<TrainingGroup> findByCoachId(int coachId) {
        List<TrainingGroup> groups = new ArrayList<>();
        String sql = "SELECT tg.group_id, tg.group_name, tg.description, tg.skill_level, " +
                     "tg.max_capacity, tg.is_active, " +
                     "(SELECT COUNT(*) FROM group_gymnasts gg WHERE gg.group_id = tg.group_id) AS current_size, " +
                     "(SELECT COUNT(*) FROM group_coaches gc2 WHERE gc2.group_id = tg.group_id) AS coach_count " +
                     "FROM training_groups tg INNER JOIN group_coaches gc ON tg.group_id = gc.group_id " +
                     "WHERE gc.coach_id = ? ORDER BY tg.group_name";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, coachId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    groups.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding groups by coach ID: " + e.getMessage());
            e.printStackTrace();
        }
        return groups;
    }

    /**
     * Finds all gymnasts assigned to a specific training group.
     * Convenience method that delegates to GymnastDAO.findByGroupId.
     *
     * @param groupId the training group ID
     * @return a list of gymnasts in the group
     */
    public static List<Gymnast> findGymnastsByGroupId(int groupId) {
        return GymnastDAO.findByGroupId(groupId);
    }

    /**
     * Maps a ResultSet row to a TrainingGroup object.
     *
     * @param rs the ResultSet positioned at the current row
     * @return a populated TrainingGroup object
     * @throws SQLException if a database access error occurs
     */
    private static TrainingGroup mapRow(ResultSet rs) throws SQLException {
        TrainingGroup group = new TrainingGroup();
        group.setGroupId(rs.getInt("group_id"));
        group.setGroupName(rs.getString("group_name"));
        group.setDescription(rs.getString("description"));
        group.setSkillLevel(rs.getString("skill_level"));
        group.setMaxCapacity(rs.getInt("max_capacity"));
        group.setActive(rs.getBoolean("is_active"));
        group.setCurrentSize(rs.getInt("current_size"));
        group.setCoachCount(rs.getInt("coach_count"));
        return group;
    }
}
