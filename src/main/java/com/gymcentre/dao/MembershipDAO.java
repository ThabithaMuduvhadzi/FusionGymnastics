package com.gymcentre.dao;

import com.gymcentre.model.Membership;
import com.gymcentre.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Membership entity.
 * Handles all database operations related to the memberships table.
 */
public class MembershipDAO {

    private static final String BASE_SELECT =
            "SELECT m.membership_id, m.gymnast_id, m.membership_type, m.start_date, m.end_date, " +
            "m.status, m.fee, m.notes, " +
            "CONCAT(g.first_name, ' ', g.last_name) AS gymnast_name " +
            "FROM memberships m " +
            "LEFT JOIN gymnasts g ON m.gymnast_id = g.gymnast_id";

    /**
     * Finds a membership by its ID, including gymnast name.
     *
     * @param membershipId the membership ID to search for
     * @return the Membership object if found, null otherwise
     */
    public static Membership findById(int membershipId) {
        String sql = BASE_SELECT + " WHERE m.membership_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, membershipId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding membership by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Retrieves all memberships with gymnast names.
     *
     * @return a list of all memberships
     */
    public static List<Membership> findAll() {
        List<Membership> memberships = new ArrayList<>();
        String sql = BASE_SELECT + " ORDER BY m.end_date DESC";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                memberships.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding all memberships: " + e.getMessage());
            e.printStackTrace();
        }
        return memberships;
    }

    /**
     * Retrieves all active memberships.
     *
     * @return a list of active memberships
     */
    public static List<Membership> findActive() {
        List<Membership> memberships = new ArrayList<>();
        String sql = BASE_SELECT + " WHERE m.status = 'Active' ORDER BY m.end_date";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                memberships.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding active memberships: " + e.getMessage());
            e.printStackTrace();
        }
        return memberships;
    }

    /**
     * Retrieves all expired memberships.
     *
     * @return a list of expired memberships
     */
    public static List<Membership> findExpired() {
        List<Membership> memberships = new ArrayList<>();
        String sql = BASE_SELECT + " WHERE m.status = 'Expired' ORDER BY m.end_date DESC";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                memberships.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding expired memberships: " + e.getMessage());
            e.printStackTrace();
        }
        return memberships;
    }

    /**
     * Finds memberships that are expiring soon (within the given number of days).
     * Only considers memberships with status 'Active'.
     *
     * @param days the number of days to look ahead
     * @return a list of memberships expiring within the given days
     */
    public static List<Membership> findExpiringSoon(int days) {
        List<Membership> memberships = new ArrayList<>();
        String sql = BASE_SELECT + " WHERE m.status = 'Active' " +
                     "AND m.end_date BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL ? DAY) " +
                     "ORDER BY m.end_date";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, days);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    memberships.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding expiring memberships: " + e.getMessage());
            e.printStackTrace();
        }
        return memberships;
    }

    /**
     * Finds all memberships for a specific gymnast.
     *
     * @param gymnastId the gymnast ID
     * @return a list of memberships for the gymnast
     */
    public static List<Membership> findByGymnastId(int gymnastId) {
        List<Membership> memberships = new ArrayList<>();
        String sql = BASE_SELECT + " WHERE m.gymnast_id = ? ORDER BY m.end_date DESC";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, gymnastId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    memberships.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding memberships by gymnast ID: " + e.getMessage());
            e.printStackTrace();
        }
        return memberships;
    }

    /**
     * Saves a new membership to the database.
     *
     * @param membership the membership to save
     * @return true if the membership was saved successfully
     */
    public static boolean save(Membership membership) {
        String sql = "INSERT INTO memberships (gymnast_id, membership_type, start_date, end_date, " +
                     "status, fee, notes) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, membership.getGymnastId());
            ps.setString(2, membership.getMembershipType());
            ps.setDate(3, membership.getStartDate());
            ps.setDate(4, membership.getEndDate());
            ps.setString(5, membership.getStatus());
            ps.setDouble(6, membership.getFee());
            ps.setString(7, membership.getNotes());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        membership.setMembershipId(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error saving membership: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Updates an existing membership's details.
     *
     * @param membership the membership with updated information
     * @return true if the membership was updated successfully
     */
    public static boolean update(Membership membership) {
        String sql = "UPDATE memberships SET gymnast_id = ?, membership_type = ?, start_date = ?, " +
                     "end_date = ?, status = ?, fee = ?, notes = ? WHERE membership_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, membership.getGymnastId());
            ps.setString(2, membership.getMembershipType());
            ps.setDate(3, membership.getStartDate());
            ps.setDate(4, membership.getEndDate());
            ps.setString(5, membership.getStatus());
            ps.setDouble(6, membership.getFee());
            ps.setString(7, membership.getNotes());
            ps.setInt(8, membership.getMembershipId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating membership: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Updates the status of a membership.
     *
     * @param membershipId the membership ID
     * @param status       the new status (e.g., "Active", "Expired", "Cancelled")
     * @return true if the status was updated successfully
     */
    public static boolean updateStatus(int membershipId, String status) {
        String sql = "UPDATE memberships SET status = ? WHERE membership_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, membershipId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating membership status: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Counts the number of active memberships.
     *
     * @return the active membership count
     */
    public static int countActive() {
        String sql = "SELECT COUNT(*) FROM memberships WHERE status = 'Active'";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting active memberships: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Counts the number of memberships expiring within the given number of days.
     *
     * @param days the number of days to look ahead
     * @return the count of expiring memberships
     */
    public static int countExpiringSoon(int days) {
        String sql = "SELECT COUNT(*) FROM memberships WHERE status = 'Active' " +
                     "AND end_date BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL ? DAY)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, days);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error counting expiring memberships: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Maps a ResultSet row to a Membership object.
     *
     * @param rs the ResultSet positioned at the current row
     * @return a populated Membership object
     * @throws SQLException if a database access error occurs
     */
    private static Membership mapRow(ResultSet rs) throws SQLException {
        Membership membership = new Membership();
        membership.setMembershipId(rs.getInt("membership_id"));
        membership.setGymnastId(rs.getInt("gymnast_id"));
        membership.setMembershipType(rs.getString("membership_type"));
        membership.setStartDate(rs.getDate("start_date"));
        membership.setEndDate(rs.getDate("end_date"));
        membership.setStatus(rs.getString("status"));
        membership.setFee(rs.getDouble("fee"));
        membership.setNotes(rs.getString("notes"));
        membership.setGymnastName(rs.getString("gymnast_name"));
        return membership;
    }
}
