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
        if (user == null || !PasswordUtil.checkPassword(password, user.getPasswordHash())) {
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
}
