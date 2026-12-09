package com.gymcentre.servlet;

import com.gymcentre.model.User;
import com.gymcentre.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class LogoutServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = SessionUtil.getUser(request);
        if (user != null) {
            logActivity(request, "LOGOUT", user.getFullName() + " logged out.");
        }
        SessionUtil.invalidateSession(request);
        response.sendRedirect(request.getContextPath() + "/login?message=logged_out");
    }
}
