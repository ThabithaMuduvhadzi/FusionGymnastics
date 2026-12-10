package com.gymcentre.servlet;

import com.gymcentre.dao.ActivityLogDAO;
import com.gymcentre.dao.SettingsDAO;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class SettingsServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null || action.isEmpty()) action = "index";

        switch (action) {
            case "centre":
                request.setAttribute("settings", SettingsDAO.getAllSettings());
                render(request, response, "settings/centre");
                break;
            case "logs":
                request.setAttribute("logs", ActivityLogDAO.findAll());
                render(request, response, "settings/logs");
                break;
            default:
                render(request, response, "settings/index");
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("update-centre".equals(request.getParameter("action"))) {
            for (String key : new String[]{"centre_name", "centre_address", "centre_phone", "centre_email", "centre_website"}) {
                SettingsDAO.setSetting(key, request.getParameter(key));
            }
            logActivity(request, "UPDATE_SETTINGS", "Updated centre information.");
            redirectSuccess(request, response, "/settings?action=centre", "Centre information updated successfully.");
            return;
        }
        response.sendRedirect(request.getContextPath() + "/settings");
    }
}
