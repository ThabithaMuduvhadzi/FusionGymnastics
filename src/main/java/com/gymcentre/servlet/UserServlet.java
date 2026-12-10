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
 * Handles user account management (ADMIN only).
 */
public class UserServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if (action == null || action.isEmpty()) action = "list";

        switch (action) {
            case "add":
                request.setAttribute("mode", "add");
                request.getRequestDispatcher("/WEB-INF/views/settings/user-form.jsp").forward(request, response);
                break;

            case "edit":
                int id = Integer.parseInt(request.getParameter("id"));
                User u = UserDAO.findById(id);
                if (u == null) {
                    request.getSession().setAttribute("errorMessage", "User not found.");
                    response.sendRedirect(request.getContextPath() + "/users");
                    return;
                }
                request.setAttribute("mode", "edit");
                request.setAttribute("userAccount", u);
                request.getRequestDispatcher("/WEB-INF/views/settings/user-form.jsp").forward(request, response);
                break;

            case "list":
            default:
                request.setAttribute("users", UserDAO.findAll());
                request.getRequestDispatcher("/WEB-INF/views/settings/users.jsp").forward(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User currentUser = SessionUtil.getUser(request);
        String action = request.getParameter("action");
        if (action == null) action = "save";

        switch (action) {
            case "save":
                String username = request.getParameter("username").trim();
                String password = request.getParameter("password");
                User newUser = new User();
                newUser.setUsername(username);
                newUser.setPasswordHash(PasswordUtil.hashPassword(password));
                newUser.setFullName(request.getParameter("fullName").trim());
                newUser.setEmail(request.getParameter("email"));
                newUser.setRole(request.getParameter("role"));
                newUser.setActive(true);

                if (UserDAO.save(newUser)) {
                    ActivityLogDAO.save(currentUser.getUserId(), "CREATE_USER",
                            "Created user account: " + username, SessionUtil.getClientIp(request));
                    request.getSession().setAttribute("successMessage", "User created successfully.");
                } else {
                    request.getSession().setAttribute("errorMessage", "Failed to create user (username may already exist).");
                }
                response.sendRedirect(request.getContextPath() + "/users");
                break;

            case "update":
                int userId = Integer.parseInt(request.getParameter("userId"));
                User existing = UserDAO.findById(userId);
                if (existing != null) {
                    existing.setUsername(request.getParameter("username").trim());
                    existing.setFullName(request.getParameter("fullName").trim());
                    existing.setEmail(request.getParameter("email"));
                    existing.setRole(request.getParameter("role"));
                    existing.setActive(request.getParameter("active") != null);
                    if (UserDAO.update(existing)) {
                        ActivityLogDAO.save(currentUser.getUserId(), "UPDATE_USER",
                                "Updated user account: " + existing.getUsername(), SessionUtil.getClientIp(request));
                        request.getSession().setAttribute("successMessage", "User updated successfully.");
                    }
                }
                response.sendRedirect(request.getContextPath() + "/users");
                break;

            case "toggle-status":
                int toggleId = Integer.parseInt(request.getParameter("id"));
                if (toggleId == currentUser.getUserId()) {
                    request.getSession().setAttribute("errorMessage", "You cannot deactivate your own account.");
                } else if (UserDAO.toggleStatus(toggleId)) {
                    ActivityLogDAO.save(currentUser.getUserId(), "TOGGLE_USER_STATUS",
                            "Toggled status for user #" + toggleId, SessionUtil.getClientIp(request));
                    request.getSession().setAttribute("successMessage", "User status updated.");
                }
                response.sendRedirect(request.getContextPath() + "/users");
                break;

            default:
                response.sendRedirect(request.getContextPath() + "/users");
        }
    }
}
