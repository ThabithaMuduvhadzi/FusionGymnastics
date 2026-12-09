package com.gymcentre.util;

import com.gymcentre.model.User;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/**
 * Utility class for managing HTTP session data.
 * Provides convenience methods for login/logout and role checks.
 */
public class SessionUtil {

    private static final String USER_SESSION_KEY = "loggedInUser";

    /**
     * Stores the authenticated user in the session.
     */
    public static void setUser(HttpServletRequest request, User user) {
        HttpSession session = request.getSession(true);
        session.setAttribute(USER_SESSION_KEY, user);
    }

    /**
     * Retrieves the authenticated user from the session.
     * @return The User object, or null if not logged in.
     */
    public static User getUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return null;
        return (User) session.getAttribute(USER_SESSION_KEY);
    }

    /**
     * Checks whether a user is currently logged in.
     */
    public static boolean isLoggedIn(HttpServletRequest request) {
        return getUser(request) != null;
    }

    /**
     * Checks whether the logged-in user has the ADMIN role.
     */
    public static boolean isAdmin(HttpServletRequest request) {
        User user = getUser(request);
        return user != null && user.isAdmin();
    }

    /**
     * Checks whether the logged-in user has the COACH role.
     */
    public static boolean isCoach(HttpServletRequest request) {
        User user = getUser(request);
        return user != null && user.isCoach();
    }

    /**
     * Invalidates the current session, logging the user out.
     */
    public static void invalidateSession(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    /**
     * Gets the IP address of the client making the request.
     * Checks for proxy headers first.
     */
    public static String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // If multiple IPs (proxy chain), take the first
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
