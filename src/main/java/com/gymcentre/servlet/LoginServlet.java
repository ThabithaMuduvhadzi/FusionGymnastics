package com.gymcentre.servlet;

import com.gymcentre.dao.ActivityLogDAO;
import com.gymcentre.dao.UserDAO;
import com.gymcentre.model.User;
import com.gymcentre.util.DatabaseUtil;
import com.gymcentre.util.PasswordUtil;
import com.gymcentre.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Handles user login (GET displays login form, POST authenticates user).
 */
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (SessionUtil.isLoggedIn(request)) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }
        String msg = request.getParameter("message");
        if ("logged_out".equals(msg)) {
            request.setAttribute("message", "You have been logged out successfully.");
        }
        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            request.setAttribute("error", "Please enter both username and password.");
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
            return;
        }

        User user = UserDAO.findByUsername(username.trim());
        if (user == null) {
            String dbError = diagnoseDatabaseError();
            request.setAttribute("error", dbError != null ? dbError : "Invalid username or password.");
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
            return;
        }
        if (!PasswordUtil.checkPassword(password, user.getPasswordHash())) {
            request.setAttribute("error", "Invalid username or password.");
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
            return;
        }

        if (!user.isActive()) {
            request.setAttribute("error", "Your account has been deactivated. Contact an administrator.");
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
            return;
        }

        SessionUtil.setUser(request, user);
        ActivityLogDAO.save(user.getUserId(), "LOGIN",
                user.getFullName() + " logged in.", SessionUtil.getClientIp(request));

        response.sendRedirect(request.getContextPath() + "/dashboard");
    }

    /**
     * Checks whether a missing user lookup was caused by a database connectivity
     * or uninitialized schema issue so the login screen reports an actionable error.
     */
    private String diagnoseDatabaseError() {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM users LIMIT 1")) {
            ps.executeQuery();
            return null;
        } catch (SQLException e) {
            String msg = e.getMessage() != null ? e.getMessage() : "";
            if (msg.contains("doesn't exist") || msg.contains("Unknown database")) {
                return "Database schema is not initialized. Import database/schema.sql into your MySQL database.";
            }
            return "Unable to connect to the database. Verify DB_URL, DB_USERNAME, and DB_PASSWORD.";
        } catch (Exception e) {
            return "Database configuration error. Check server logs and environment variables.";
        }
    }
}
