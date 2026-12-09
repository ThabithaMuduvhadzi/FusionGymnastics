package com.gymcentre.servlet;

import com.gymcentre.dao.ActivityLogDAO;
import com.gymcentre.dao.UserDAO;
import com.gymcentre.model.User;
import com.gymcentre.util.PasswordUtil;
import com.gymcentre.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Handles password changes for the currently logged-in user.
 */
public class ChangePasswordServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/change-password.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User currentUser = SessionUtil.getUser(request);
        String currentPassword = request.getParameter("currentPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        if (currentPassword == null || newPassword == null || confirmPassword == null
                || newPassword.length() < 6) {
            request.setAttribute("error", "New password must be at least 6 characters long.");
            request.getRequestDispatcher("/WEB-INF/views/change-password.jsp").forward(request, response);
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            request.setAttribute("error", "New passwords do not match.");
            request.getRequestDispatcher("/WEB-INF/views/change-password.jsp").forward(request, response);
            return;
        }

        if (!PasswordUtil.checkPassword(currentPassword, currentUser.getPasswordHash())) {
            request.setAttribute("error", "Current password is incorrect.");
            request.getRequestDispatcher("/WEB-INF/views/change-password.jsp").forward(request, response);
            return;
        }

        String newHash = PasswordUtil.hashPassword(newPassword);
        if (UserDAO.updatePassword(currentUser.getUserId(), newHash)) {
            currentUser.setPasswordHash(newHash);
            ActivityLogDAO.save(currentUser.getUserId(), "CHANGE_PASSWORD",
                    "User changed their password.", SessionUtil.getClientIp(request));
            request.setAttribute("message", "Password updated successfully.");
        } else {
            request.setAttribute("error", "Failed to update password. Please try again.");
        }

        request.getRequestDispatcher("/WEB-INF/views/change-password.jsp").forward(request, response);
    }
}
