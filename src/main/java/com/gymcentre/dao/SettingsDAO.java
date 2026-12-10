package com.gymcentre.dao;

import com.gymcentre.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class SettingsDAO extends BaseDAO {

    public static String getSetting(String key) {
        return queryOne("SELECT setting_value FROM centre_settings WHERE setting_key = ?",
                rs -> rs.getString("setting_value"), key);
    }

    public static boolean setSetting(String key, String value) {
        String sql = "INSERT INTO centre_settings (setting_key, setting_value) VALUES (?, ?) " +
                     "ON DUPLICATE KEY UPDATE setting_value = VALUES(setting_value)";
        return executeUpdate(sql, key, value);
    }

    public static Map<String, String> getAllSettings() {
        Map<String, String> settings = new LinkedHashMap<>();
        String sql = "SELECT setting_key, setting_value FROM centre_settings ORDER BY setting_key";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                settings.put(rs.getString("setting_key"), rs.getString("setting_value"));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all settings: " + e.getMessage());
            e.printStackTrace();
        }
        return settings;
    }
}
