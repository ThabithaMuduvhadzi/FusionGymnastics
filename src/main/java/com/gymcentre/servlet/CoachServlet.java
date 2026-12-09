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
import java.util.List;

/**
 * Handles CRUD operations and profile viewing for coaches.
 */
public class CoachServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if (action == null || action.isEmpty()) action = "list";

        switch (action) {
            case "add":
                request.setAttribute("mode", "add");
                request.setAttribute("availableUsers", UserDAO.findAll());
                request.getRequestDispatcher("/WEB-INF/views/coach/form.jsp").forward(request, response);
                break;

            case "edit":
                int editId = Integer.parseInt(request.getParameter("id"));
                Coach cEdit = CoachDAO.findById(editId);
                if (cEdit == null) {
                    request.getSession().setAttribute("errorMessage", "Coach not found.");
                    response.sendRedirect(request.getContextPath() + "/coaches");
                    return;
                }
                request.setAttribute("mode", "edit");
                request.setAttribute("coach", cEdit);
                request.setAttribute("availableUsers", UserDAO.findAll());
                request.getRequestDispatcher("/WEB-INF/views/coach/form.jsp").forward(request, response);
                break;

            case "view":
                int viewId = Integer.parseInt(request.getParameter("id"));
                Coach cView = CoachDAO.findById(viewId);
                if (cView == null) {
                    request.getSession().setAttribute("errorMessage", "Coach not found.");
                    response.sendRedirect(request.getContextPath() + "/coaches");
                    return;
                }
                request.setAttribute("coach", cView);
                request.setAttribute("assignedGroups", TrainingGroupDAO.findByCoachId(viewId));
                request.getRequestDispatcher("/WEB-INF/views/coach/view.jsp").forward(request, response);
                break;

            case "list":
            default:
                String search = request.getParameter("search");
                List<Coach> coaches = (search != null && !search.trim().isEmpty())
                        ? CoachDAO.search(search.trim())
                        : CoachDAO.findAll();
                request.setAttribute("coaches", coaches);
                request.setAttribute("search", search);
                request.getRequestDispatcher("/WEB-INF/views/coach/list.jsp").forward(request, response);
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
                Coach c = new Coach();
                if (isUpdate) {
                    c.setCoachId(Integer.parseInt(request.getParameter("coachId")));
                    c.setActive(request.getParameter("active") != null);
                } else {
                    c.setActive(true);
                }
                c.setFirstName(request.getParameter("firstName").trim());
                c.setLastName(request.getParameter("lastName").trim());
                c.setEmail(request.getParameter("email"));
                c.setPhone(request.getParameter("phone"));
                c.setSpecialization(request.getParameter("specialization"));

                String dob = request.getParameter("dateOfBirth");
                c.setDateOfBirth((dob != null && !dob.isEmpty()) ? Date.valueOf(dob) : null);

                String hire = request.getParameter("hireDate");
                c.setHireDate((hire != null && !hire.isEmpty()) ? Date.valueOf(hire) : null);

                String uid = request.getParameter("userId");
                c.setUserId((uid != null && !uid.isEmpty()) ? Integer.parseInt(uid) : null);

                boolean ok = isUpdate ? CoachDAO.update(c) : CoachDAO.save(c);
                if (ok) {
                    ActivityLogDAO.save(currentUser.getUserId(),
                            isUpdate ? "UPDATE_COACH" : "CREATE_COACH",
                            (isUpdate ? "Updated" : "Added") + " coach: " + c.getFullName(),
                            SessionUtil.getClientIp(request));
                    request.getSession().setAttribute("successMessage",
                            "Coach " + (isUpdate ? "updated" : "added") + " successfully.");
                } else {
                    request.getSession().setAttribute("errorMessage", "Failed to save coach.");
                }
                response.sendRedirect(request.getContextPath() + "/coaches");
                break;

            case "delete":
                int delId = Integer.parseInt(request.getParameter("id"));
                if (CoachDAO.deactivate(delId)) {
                    ActivityLogDAO.save(currentUser.getUserId(), "DEACTIVATE_COACH",
                            "Deactivated coach #" + delId, SessionUtil.getClientIp(request));
                    request.getSession().setAttribute("successMessage", "Coach deactivated.");
                }
                response.sendRedirect(request.getContextPath() + "/coaches");
                break;

            default:
                response.sendRedirect(request.getContextPath() + "/coaches");
        }
    }
}
