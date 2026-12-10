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
 * Handles Membership management: listing, filtering, registering, editing, and status updates.
 */
public class MembershipServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if (action == null || action.isEmpty()) action = "list";

        switch (action) {
            case "add":
                request.setAttribute("mode", "add");
                request.setAttribute("gymnasts", GymnastDAO.findActive());
                request.getRequestDispatcher("/WEB-INF/views/membership/form.jsp").forward(request, response);
                break;

            case "edit":
                int id = Integer.parseInt(request.getParameter("id"));
                Membership m = MembershipDAO.findById(id);
                if (m == null) {
                    request.getSession().setAttribute("errorMessage", "Membership not found.");
                    response.sendRedirect(request.getContextPath() + "/memberships");
                    return;
                }
                request.setAttribute("mode", "edit");
                request.setAttribute("membership", m);
                request.setAttribute("gymnasts", GymnastDAO.findActive());
                request.getRequestDispatcher("/WEB-INF/views/membership/form.jsp").forward(request, response);
                break;

            case "expiring":
                request.setAttribute("memberships", MembershipDAO.findExpiringSoon(30));
                request.setAttribute("filterStatus", "expiring");
                request.getRequestDispatcher("/WEB-INF/views/membership/list.jsp").forward(request, response);
                break;

            case "list":
            default:
                String status = request.getParameter("status");
                List<Membership> list;
                if ("Active".equals(status)) {
                    list = MembershipDAO.findActive();
                } else if ("Expired".equals(status)) {
                    list = MembershipDAO.findExpired();
                } else {
                    list = MembershipDAO.findAll();
                }
                request.setAttribute("memberships", list);
                request.setAttribute("filterStatus", status);
                request.getRequestDispatcher("/WEB-INF/views/membership/list.jsp").forward(request, response);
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
                Membership m = new Membership();
                if (isUpdate) {
                    m.setMembershipId(Integer.parseInt(request.getParameter("membershipId")));
                }
                m.setGymnastId(Integer.parseInt(request.getParameter("gymnastId")));
                m.setMembershipType(request.getParameter("membershipType"));
                m.setStartDate(Date.valueOf(request.getParameter("startDate")));
                m.setEndDate(Date.valueOf(request.getParameter("endDate")));
                m.setStatus(request.getParameter("status") != null ? request.getParameter("status") : "Active");
                String feeStr = request.getParameter("fee");
                m.setFee((feeStr != null && !feeStr.isEmpty()) ? Double.parseDouble(feeStr) : 0.0);
                m.setNotes(request.getParameter("notes"));

                boolean ok = isUpdate ? MembershipDAO.update(m) : MembershipDAO.save(m);
                if (ok) {
                    ActivityLogDAO.save(currentUser.getUserId(),
                            isUpdate ? "UPDATE_MEMBERSHIP" : "CREATE_MEMBERSHIP",
                            (isUpdate ? "Updated" : "Registered") + " membership for gymnast #" + m.getGymnastId(),
                            SessionUtil.getClientIp(request));
                    request.getSession().setAttribute("successMessage",
                            "Membership " + (isUpdate ? "updated" : "registered") + " successfully.");
                } else {
                    request.getSession().setAttribute("errorMessage", "Failed to save membership.");
                }
                response.sendRedirect(request.getContextPath() + "/memberships");
                break;

            case "update-status":
                int mId = Integer.parseInt(request.getParameter("id"));
                String newStatus = request.getParameter("status");
                if (MembershipDAO.updateStatus(mId, newStatus)) {
                    ActivityLogDAO.save(currentUser.getUserId(), "UPDATE_MEMBERSHIP_STATUS",
                            "Updated membership #" + mId + " status to " + newStatus, SessionUtil.getClientIp(request));
                    request.getSession().setAttribute("successMessage", "Membership status updated to " + newStatus + ".");
                }
                response.sendRedirect(request.getContextPath() + "/memberships");
                break;

            default:
                response.sendRedirect(request.getContextPath() + "/memberships");
        }
    }
}
