package com.gymcentre.servlet;

import com.gymcentre.dao.ActivityLogDAO;
import com.gymcentre.model.User;
import com.gymcentre.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Base Servlet providing shared view rendering, flash redirects, parameter parsing, and activity logging.
 */
public abstract class BaseServlet extends HttpServlet {

    protected void render(HttpServletRequest req, HttpServletResponse resp, String view)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp").forward(req, resp);
    }

    protected void redirectSuccess(HttpServletRequest req, HttpServletResponse resp, String path, String message)
            throws IOException {
        req.getSession().setAttribute("successMessage", message);
        resp.sendRedirect(req.getContextPath() + path);
    }

    protected void redirectError(HttpServletRequest req, HttpServletResponse resp, String path, String message)
            throws IOException {
        req.getSession().setAttribute("errorMessage", message);
        resp.sendRedirect(req.getContextPath() + path);
    }

    protected int parseInt(String val, int fallback) {
        if (val == null || val.trim().isEmpty()) {
            return fallback;
        }
        try {
            return Integer.parseInt(val.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    protected void logActivity(HttpServletRequest req, String action, String details) {
        User user = SessionUtil.getUser(req);
        if (user != null) {
            ActivityLogDAO.save(user.getUserId(), action, details, SessionUtil.getClientIp(req));
        }
    }
}
