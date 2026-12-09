package com.gymcentre.dao;

import com.gymcentre.model.ActivityLog;
import com.gymcentre.util.DatabaseUtil;

import java.sql.*;
import java.util.List;

public class ActivityLogDAO extends BaseDAO {

    private static final String BASE_SELECT =
            "SELECT al.log_id, al.user_id, al.action, al.details, al.ip_address, al.created_at, " +
            "u.full_name AS user_name FROM activity_logs al LEFT JOIN users u ON al.user_id = u.user_id ";

    public static boolean save(ActivityLog log) {
        String sql = "INSERT INTO activity_logs (user_id, action, details, ip_address) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, log.getUserId());
            ps.setString(2, log.getAction());
            ps.setString(3, log.getDetails());
            ps.setString(4, log.getIpAddress());
            if (ps.executeUpdate() > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) log.setLogId(keys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error saving activity log: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public static boolean save(int userId, String action, String details, String ipAddress) {
        ActivityLog log = new ActivityLog();
        log.setUserId(userId);
        log.setAction(action);
        log.setDetails(details);
        log.setIpAddress(ipAddress);
        return save(log);
    }

    public static List<ActivityLog> findAll() {
        return queryList(BASE_SELECT + "ORDER BY al.created_at DESC LIMIT 100", ActivityLogDAO::mapRow);
    }

    public static List<ActivityLog> findRecent(int limit) {
        return queryList(BASE_SELECT + "ORDER BY al.created_at DESC LIMIT ?", ActivityLogDAO::mapRow, limit);
    }

    public static List<ActivityLog> findByUserId(int userId) {
        return queryList(BASE_SELECT + "WHERE al.user_id = ? ORDER BY al.created_at DESC", ActivityLogDAO::mapRow, userId);
    }

    private static ActivityLog mapRow(ResultSet rs) throws SQLException {
        ActivityLog log = new ActivityLog();
        log.setLogId(rs.getInt("log_id"));
        log.setUserId(rs.getInt("user_id"));
        log.setAction(rs.getString("action"));
        log.setDetails(rs.getString("details"));
        log.setIpAddress(rs.getString("ip_address"));
        log.setCreatedAt(rs.getTimestamp("created_at"));
        log.setUserName(rs.getString("user_name"));
        return log;
    }
}
