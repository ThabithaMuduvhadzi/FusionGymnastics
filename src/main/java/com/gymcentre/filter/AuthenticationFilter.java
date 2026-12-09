package com.gymcentre.filter;

import com.gymcentre.model.User;
import com.gymcentre.util.SessionUtil;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * Authentication and authorization filter for the Gymnastics Centre application.
 * Intercepts all requests and enforces login requirements and role-based access control.
 */
@WebFilter("/*")
public class AuthenticationFilter implements Filter {

    /** URLs that do not require authentication. */
    private static final List<String> PUBLIC_URLS = Arrays.asList(
            "/login"
    );

    /** URL prefixes that do not require authentication. */
    private static final List<String> PUBLIC_PREFIXES = Arrays.asList(
            "/assets/"
    );

    /** URLs accessible by the COACH role (exact match or prefix match). */
    private static final List<String> COACH_ALLOWED_URLS = Arrays.asList(
            "/dashboard",
            "/attendance",
            "/schedules",
            "/groups",
            "/gymnasts",
            "/change-password",
            "/logout"
    );

    /** Actions that COACH users are NOT allowed to perform on certain servlets. */
    private static final List<String> COACH_RESTRICTED_ACTIONS = Arrays.asList(
            "add", "save", "edit", "update", "delete"
    );

    /** Servlets where COACH is restricted to view-only access. */
    private static final List<String> COACH_VIEW_ONLY_SERVLETS = Arrays.asList(
            "/schedules", "/groups", "/gymnasts"
    );

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // No initialization required
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        String contextPath = request.getContextPath();
        String requestURI = request.getRequestURI();
        String path = requestURI.substring(contextPath.length());

        // Allow access to public URLs without authentication
        if (isPublicResource(path)) {
            chain.doFilter(request, response);
            return;
        }

        // Check if user is authenticated
        User currentUser = SessionUtil.getUser(request);
        if (currentUser == null) {
            response.sendRedirect(contextPath + "/login");
            return;
        }

        // Set the currentUser attribute for use in JSPs
        request.setAttribute("currentUser", currentUser);

        // ADMIN has full access to everything
        if ("ADMIN".equals(currentUser.getRole())) {
            chain.doFilter(request, response);
            return;
        }

        // COACH role-based access control
        if ("COACH".equals(currentUser.getRole())) {
            if (isCoachAllowed(request, path)) {
                chain.doFilter(request, response);
            } else {
                request.getRequestDispatcher("/WEB-INF/views/error/access-denied.jsp")
                       .forward(request, response);
            }
            return;
        }

        // Unknown role – deny access
        request.getRequestDispatcher("/WEB-INF/views/error/access-denied.jsp")
               .forward(request, response);
    }

    @Override
    public void destroy() {
        // No cleanup required
    }

    /**
     * Checks whether the requested path is a public resource.
     *
     * @param path the request path relative to the context root
     * @return true if the resource is publicly accessible
     */
    private boolean isPublicResource(String path) {
        // Exact match public URLs
        if (PUBLIC_URLS.contains(path)) {
            return true;
        }

        // Prefix match (assets, etc.)
        for (String prefix : PUBLIC_PREFIXES) {
            if (path.startsWith(prefix)) {
                return true;
            }
        }

        // Allow error pages
        if (path.startsWith("/error") || path.isEmpty() || path.equals("/")) {
            return true;
        }

        return false;
    }

    /**
     * Determines whether a COACH user is allowed to access the requested resource.
     *
     * @param request the HTTP request
     * @param path    the request path relative to the context root
     * @return true if the COACH is allowed access
     */
    private boolean isCoachAllowed(HttpServletRequest request, String path) {
        // Check if the path matches any allowed URL
        boolean pathAllowed = false;
        for (String allowedUrl : COACH_ALLOWED_URLS) {
            if (path.equals(allowedUrl) || path.startsWith(allowedUrl + "/") || path.startsWith(allowedUrl + "?")) {
                pathAllowed = true;
                break;
            }
        }

        if (!pathAllowed) {
            return false;
        }

        // For view-only servlets, check that the action is not a write action
        String action = request.getParameter("action");
        if (action != null && isViewOnlyServlet(path)) {
            if (COACH_RESTRICTED_ACTIONS.contains(action.toLowerCase())) {
                return false;
            }
        }

        return true;
    }

    /**
     * Checks if the given path corresponds to a servlet where COACH access is view-only.
     *
     * @param path the request path
     * @return true if the servlet is view-only for COACH users
     */
    private boolean isViewOnlyServlet(String path) {
        for (String servlet : COACH_VIEW_ONLY_SERVLETS) {
            if (path.equals(servlet) || path.startsWith(servlet + "/")) {
                return true;
            }
        }
        return false;
    }
}
