package com.gymcentre.servlet;

import com.gymcentre.dao.*;
import com.gymcentre.model.*;
import com.gymcentre.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles CRUD operations, search, and profile viewing for gymnasts.
 */
public class GymnastServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if (action == null || action.isEmpty()) action = "list";

        switch (action) {
            case "add":
                request.setAttribute("mode", "add");
                request.getRequestDispatcher("/WEB-INF/views/gymnast/form.jsp").forward(request, response);
                break;

            case "edit":
                int editId = Integer.parseInt(request.getParameter("id"));
                Gymnast gEdit = GymnastDAO.findById(editId);
                if (gEdit == null) {
                    request.getSession().setAttribute("errorMessage", "Gymnast not found.");
                    response.sendRedirect(request.getContextPath() + "/gymnasts");
                    return;
                }
                request.setAttribute("mode", "edit");
                request.setAttribute("gymnast", gEdit);
                request.getRequestDispatcher("/WEB-INF/views/gymnast/form.jsp").forward(request, response);
                break;

            case "view":
                int viewId = Integer.parseInt(request.getParameter("id"));
                Gymnast gView = GymnastDAO.findById(viewId);
                if (gView == null) {
                    request.getSession().setAttribute("errorMessage", "Gymnast not found.");
                    response.sendRedirect(request.getContextPath() + "/gymnasts");
                    return;
                }
                // Find groups this gymnast belongs to
                List<TrainingGroup> memberGroups = new ArrayList<>();
                for (TrainingGroup grp : TrainingGroupDAO.findAll()) {
                    for (Gymnast member : TrainingGroupDAO.findGymnastsByGroupId(grp.getGroupId())) {
                        if (member.getGymnastId() == viewId) {
                            memberGroups.add(grp);
                            break;
                        }
                    }
                }
                request.setAttribute("gymnast", gView);
                request.setAttribute("memberships", MembershipDAO.findByGymnastId(viewId));
                request.setAttribute("groups", memberGroups);
                request.getRequestDispatcher("/WEB-INF/views/gymnast/view.jsp").forward(request, response);
                break;

            case "list":
            case "search":
            default:
                String search = request.getParameter("search");
                String skillLevel = request.getParameter("skillLevel");
                String status = request.getParameter("status");

                List<Gymnast> list = (search != null && !search.trim().isEmpty())
                        ? GymnastDAO.search(search.trim())
                        : GymnastDAO.findAll();

                if (skillLevel != null && !skillLevel.isEmpty()) {
                    list.removeIf(g -> !skillLevel.equalsIgnoreCase(g.getSkillLevel()));
                }
                if ("active".equals(status)) {
                    list.removeIf(g -> !g.isActive());
                } else if ("inactive".equals(status)) {
                    list.removeIf(Gymnast::isActive);
                }

                request.setAttribute("gymnasts", list);
                request.setAttribute("search", search);
                request.setAttribute("skillLevel", skillLevel);
                request.setAttribute("status", status);
                request.getRequestDispatcher("/WEB-INF/views/gymnast/list.jsp").forward(request, response);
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
            case "update":
                boolean isUpdate = "update".equals(action);
                Gymnast g = new Gymnast();
                if (isUpdate) {
                    g.setGymnastId(Integer.parseInt(request.getParameter("gymnastId")));
                    g.setActive(request.getParameter("active") != null);
                } else {
                    g.setActive(true);
                }
                g.setFirstName(request.getParameter("firstName").trim());
                g.setLastName(request.getParameter("lastName").trim());
                String dob = request.getParameter("dateOfBirth");
                g.setDateOfBirth((dob != null && !dob.isEmpty()) ? Date.valueOf(dob) : null);
                g.setGender(request.getParameter("gender"));
                g.setEmail(request.getParameter("email"));
                g.setPhone(request.getParameter("phone"));
                g.setAddress(request.getParameter("address"));
                g.setEmergencyContactName(request.getParameter("emergencyContactName"));
                g.setEmergencyContactPhone(request.getParameter("emergencyContactPhone"));
                g.setSkillLevel(request.getParameter("skillLevel"));
                String enr = request.getParameter("enrollmentDate");
                g.setEnrollmentDate((enr != null && !enr.isEmpty()) ? Date.valueOf(enr) : new Date(System.currentTimeMillis()));
                g.setNotes(request.getParameter("notes"));

                boolean ok = isUpdate ? GymnastDAO.update(g) : GymnastDAO.save(g);
                if (ok) {
                    ActivityLogDAO.save(currentUser.getUserId(),
                            isUpdate ? "UPDATE_GYMNAST" : "CREATE_GYMNAST",
                            (isUpdate ? "Updated" : "Added") + " gymnast: " + g.getFullName(),
                            SessionUtil.getClientIp(request));
                    request.getSession().setAttribute("successMessage",
                            "Gymnast " + (isUpdate ? "updated" : "added") + " successfully.");
                } else {
                    request.getSession().setAttribute("errorMessage", "Failed to save gymnast.");
                }
                response.sendRedirect(request.getContextPath() + "/gymnasts");
                break;

            case "delete":
                int delId = Integer.parseInt(request.getParameter("id"));
                if (GymnastDAO.deactivate(delId)) {
                    ActivityLogDAO.save(currentUser.getUserId(), "DEACTIVATE_GYMNAST",
                            "Deactivated gymnast #" + delId, SessionUtil.getClientIp(request));
                    request.getSession().setAttribute("successMessage", "Gymnast deactivated.");
                }
                response.sendRedirect(request.getContextPath() + "/gymnasts");
                break;

            default:
                response.sendRedirect(request.getContextPath() + "/gymnasts");
        }
    }
}
