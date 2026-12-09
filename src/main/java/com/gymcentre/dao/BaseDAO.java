package com.gymcentre.dao;

import com.gymcentre.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Base Data Access Object providing shared JDBC query and update helpers.
 */
public abstract class BaseDAO {

    @FunctionalInterface
    public interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    protected static <T> List<T> queryList(String sql, RowMapper<T> mapper, Object... params) {
        List<T> list = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = prepare(conn, sql, params);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapper.map(rs));
            }
        } catch (SQLException e) {
            System.err.println("Database query error: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    protected static <T> T queryOne(String sql, RowMapper<T> mapper, Object... params) {
        List<T> list = queryList(sql, mapper, params);
        return list.isEmpty() ? null : list.get(0);
    }

    protected static int queryForInt(String sql, Object... params) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = prepare(conn, sql, params);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            System.err.println("Database scalar query error: " + e.getMessage());
            e.printStackTrace();
            return 0;
        }
    }

    protected static double queryForDouble(String sql, Object... params) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = prepare(conn, sql, params);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble(1) : 0.0;
        } catch (SQLException e) {
            System.err.println("Database scalar query error: " + e.getMessage());
            e.printStackTrace();
            return 0.0;
        }
    }

    protected static boolean executeUpdate(String sql, Object... params) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = prepare(conn, sql, params)) {
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Database update error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    protected static PreparedStatement prepare(Connection conn, String sql, Object... params) throws SQLException {
        PreparedStatement ps = conn.prepareStatement(sql);
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
        return ps;
    }
}
