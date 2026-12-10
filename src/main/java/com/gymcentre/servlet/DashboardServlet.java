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
 * Handles the main dashboard view for ADMIN and COACH roles.
 */
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User currentUser = SessionUtil.getUser(request);
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        if (currentUser.isAdmin()) {
            List<TrainingSession> upcoming = TrainingSessionDAO.findUpcoming();
            List<TrainingSession> upcomingLimited = upcoming.size() > 5 ? upcoming.subList(0, 5) : upcoming;
            List<Membership> expiring = MembershipDAO.findExpiringSoon(30);

            request.setAttribute("totalGymnasts", GymnastDAO.countAll());
            request.setAttribute("activeGymnasts", GymnastDAO.countActive());
            request.setAttribute("totalCoaches", CoachDAO.countAll());
            request.setAttribute("activeGroups", TrainingGroupDAO.countActive());
            request.setAttribute("upcomingSessionCount", TrainingSessionDAO.countUpcoming());
            request.setAttribute("activeMemberships", MembershipDAO.countActive());
            request.setAttribute("expiringMembershipCount", MembershipDAO.countExpiringSoon(30));
            request.setAttribute("attendanceRate", AttendanceDAO.getOverallAttendanceRate());
            request.setAttribute("upcomingSessions", upcomingLimited);
            request.setAttribute("expiringMemberships", expiring);
            request.setAttribute("recentLogs", ActivityLogDAO.findRecent(10));
        } else {
            Coach coach = CoachDAO.findByUserId(currentUser.getUserId());
            if (coach == null) {
                request.setAttribute("warningMessage",
                        "No coach profile is linked to your user account. Please contact an administrator.");
            } else {
                List<TrainingGroup> assignedGroups = TrainingGroupDAO.findByCoachId(coach.getCoachId());
                int totalGymnastsInGroups = 0;
                for (TrainingGroup g : assignedGroups) {
                    totalGymnastsInGroups += g.getCurrentSize();
                }
                List<TrainingSession> coachSessions = TrainingSessionDAO.findByCoachId(coach.getCoachId());
                List<TrainingSession> limitedSessions = coachSessions.size() > 5
                        ? coachSessions.subList(0, 5) : coachSessions;

                request.setAttribute("coach", coach);
                request.setAttribute("assignedGroups", assignedGroups);
                request.setAttribute("assignedGroupCount", assignedGroups.size());
                request.setAttribute("totalGymnastsInGroups", totalGymnastsInGroups);
                request.setAttribute("upcomingSessions", limitedSessions);
                request.setAttribute("upcomingSessionCount", coachSessions.size());
            }
        }

        request.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(request, response);
    }
}
