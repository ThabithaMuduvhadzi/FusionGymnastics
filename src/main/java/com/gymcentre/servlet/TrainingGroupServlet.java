package com.gymcentre.servlet;

import com.gymcentre.dao.*;
import com.gymcentre.model.*;
import com.gymcentre.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Handles Training Group CRUD operations and gymnast/coach group assignments.
 */
public class TrainingGroupServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if (action == null || action.isEmpty()) action = "list";

        switch (action) {
            case "add":
                request.setAttribute("mode", "add");
                request.getRequestDispatcher("/WEB-INF/views/group/form.jsp").forward(request, response);
                break;

            case "edit":
                int editId = Integer.parseInt(request.getParameter("id"));
                TrainingGroup gEdit = TrainingGroupDAO.findById(editId);
                if (gEdit == null) {
                    request.getSession().setAttribute("errorMessage", "Training group not found.");
                    response.sendRedirect(request.getContextPath() + "/groups");
                    return;
                }
                request.setAttribute("mode", "edit");
                request.setAttribute("group", gEdit);
                request.getRequestDispatcher("/WEB-INF/views/group/form.jsp").forward(request, response);
                break;

            case "view":
                int viewId = Integer.parseInt(request.getParameter("id"));
                TrainingGroup gView = TrainingGroupDAO.findById(viewId);
                if (gView == null) {
                    request.getSession().setAttribute("errorMessage", "Training group not found.");
                    response.sendRedirect(request.getContextPath() + "/groups");
                    return;
                }
                List<Coach> groupCoaches = CoachDAO.findByGroupId(viewId);
                List<Coach> availableCoaches = CoachDAO.findActive();
                availableCoaches.removeIf(ac -> groupCoaches.stream().anyMatch(gc -> gc.getCoachId() == ac.getCoachId()));

                request.setAttribute("group", gView);
                request.setAttribute("groupGymnasts", GymnastDAO.findByGroupId(viewId));
                request.setAttribute("groupCoaches", groupCoaches);
                request.setAttribute("availableGymnasts", GymnastDAO.findNotInGroup(viewId));
                request.setAttribute("availableCoaches", availableCoaches);
                request.getRequestDispatcher("/WEB-INF/views/group/view.jsp").forward(request, response);
                break;

            case "list":
            default:
                request.setAttribute("groups", TrainingGroupDAO.findAll());
                request.getRequestDispatcher("/WEB-INF/views/group/list.jsp").forward(request, response);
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
                TrainingGroup g = new TrainingGroup();
                if (isUpdate) {
                    g.setGroupId(Integer.parseInt(request.getParameter("groupId")));
                    g.setActive(request.getParameter("active") != null);
                } else {
                    g.setActive(true);
                }
                g.setGroupName(request.getParameter("groupName").trim());
                g.setDescription(request.getParameter("description"));
                g.setSkillLevel(request.getParameter("skillLevel"));
                g.setMaxCapacity(Integer.parseInt(request.getParameter("maxCapacity")));

                boolean ok = isUpdate ? TrainingGroupDAO.update(g) : TrainingGroupDAO.save(g);
                if (ok) {
                    ActivityLogDAO.save(currentUser.getUserId(),
                            isUpdate ? "UPDATE_GROUP" : "CREATE_GROUP",
                            (isUpdate ? "Updated" : "Created") + " training group: " + g.getGroupName(),
                            SessionUtil.getClientIp(request));
                    request.getSession().setAttribute("successMessage",
                            "Training group " + (isUpdate ? "updated" : "created") + " successfully.");
                } else {
                    request.getSession().setAttribute("errorMessage", "Failed to save training group.");
                }
                response.sendRedirect(request.getContextPath() + "/groups");
                break;

            case "delete":
                int delId = Integer.parseInt(request.getParameter("id"));
                if (TrainingGroupDAO.deactivate(delId)) {
                    ActivityLogDAO.save(currentUser.getUserId(), "DEACTIVATE_GROUP",
                            "Deactivated training group #" + delId, SessionUtil.getClientIp(request));
                    request.getSession().setAttribute("successMessage", "Training group deactivated.");
                }
                response.sendRedirect(request.getContextPath() + "/groups");
                break;

            case "assign-gymnast": {
                int groupId = Integer.parseInt(request.getParameter("groupId"));
                int gymnastId = Integer.parseInt(request.getParameter("gymnastId"));
                TrainingGroup grp = TrainingGroupDAO.findById(groupId);
                if (grp != null && grp.isFull()) {
                    request.getSession().setAttribute("errorMessage", "Group has reached maximum capacity.");
                } else if (TrainingGroupDAO.addGymnast(groupId, gymnastId)) {
                    ActivityLogDAO.save(currentUser.getUserId(), "ASSIGN_GYMNAST",
                            "Assigned gymnast #" + gymnastId + " to group #" + groupId, SessionUtil.getClientIp(request));
                    request.getSession().setAttribute("successMessage", "Gymnast assigned to group.");
                }
                response.sendRedirect(request.getContextPath() + "/groups?action=view&id=" + groupId);
                break;
            }

            case "remove-gymnast": {
                int groupId = Integer.parseInt(request.getParameter("groupId"));
                int gymnastId = Integer.parseInt(request.getParameter("gymnastId"));
                if (TrainingGroupDAO.removeGymnast(groupId, gymnastId)) {
                    ActivityLogDAO.save(currentUser.getUserId(), "REMOVE_GYMNAST",
                            "Removed gymnast #" + gymnastId + " from group #" + groupId, SessionUtil.getClientIp(request));
                    request.getSession().setAttribute("successMessage", "Gymnast removed from group.");
                }
                response.sendRedirect(request.getContextPath() + "/groups?action=view&id=" + groupId);
                break;
            }

            case "assign-coach": {
                int groupId = Integer.parseInt(request.getParameter("groupId"));
                int coachId = Integer.parseInt(request.getParameter("coachId"));
                if (TrainingGroupDAO.addCoach(groupId, coachId)) {
                    ActivityLogDAO.save(currentUser.getUserId(), "ASSIGN_COACH",
                            "Assigned coach #" + coachId + " to group #" + groupId, SessionUtil.getClientIp(request));
                    request.getSession().setAttribute("successMessage", "Coach assigned to group.");
                }
                response.sendRedirect(request.getContextPath() + "/groups?action=view&id=" + groupId);
                break;
            }

            case "remove-coach": {
                int groupId = Integer.parseInt(request.getParameter("groupId"));
                int coachId = Integer.parseInt(request.getParameter("coachId"));
                if (TrainingGroupDAO.removeCoach(groupId, coachId)) {
                    ActivityLogDAO.save(currentUser.getUserId(), "REMOVE_COACH",
                            "Removed coach #" + coachId + " from group #" + groupId, SessionUtil.getClientIp(request));
                    request.getSession().setAttribute("successMessage", "Coach removed from group.");
                }
                response.sendRedirect(request.getContextPath() + "/groups?action=view&id=" + groupId);
                break;
            }

            default:
                response.sendRedirect(request.getContextPath() + "/groups");
        }
    }
}
