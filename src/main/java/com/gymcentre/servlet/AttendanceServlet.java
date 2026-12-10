package com.gymcentre.servlet;

import com.gymcentre.dao.*;
import com.gymcentre.model.*;
import com.gymcentre.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;

/**
 * Handles attendance recording, history viewing, and summary statistics.
 */
public class AttendanceServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User currentUser = SessionUtil.getUser(request);
        String action = request.getParameter("action");
        if (action == null || action.isEmpty()) action = "list";

        switch (action) {
            case "record":
                int sessionId = Integer.parseInt(request.getParameter("sessionId"));
                TrainingSession session = TrainingSessionDAO.findById(sessionId);
                if (session == null) {
                    request.getSession().setAttribute("errorMessage", "Session not found.");
                    response.sendRedirect(request.getContextPath() + "/attendance");
                    return;
                }
                if (currentUser.isCoach()) {
                    Coach coach = CoachDAO.findByUserId(currentUser.getUserId());
                    if (coach == null || session.getCoachId() == null || session.getCoachId() != coach.getCoachId()) {
                        request.getRequestDispatcher("/WEB-INF/views/error/access-denied.jsp").forward(request, response);
                        return;
                    }
                }
                List<Gymnast> gymnasts = TrainingGroupDAO.findGymnastsByGroupId(session.getGroupId());
                List<Attendance> existing = AttendanceDAO.findBySessionId(sessionId);
                Map<Integer, String> existingStatus = new HashMap<>();
                for (Attendance a : existing) {
                    existingStatus.put(a.getGymnastId(), a.getStatus());
                }
                request.setAttribute("trainingSession", session);
                request.setAttribute("gymnasts", gymnasts);
                request.setAttribute("existingStatus", existingStatus);
                request.getRequestDispatcher("/WEB-INF/views/attendance/record.jsp").forward(request, response);
                break;

            case "history":
                String gymnastIdStr = request.getParameter("gymnastId");
                String sessionIdStr = request.getParameter("sessionId");
                List<Attendance> records;
                if (gymnastIdStr != null && !gymnastIdStr.isEmpty()) {
                    records = AttendanceDAO.findByGymnastId(Integer.parseInt(gymnastIdStr));
                } else if (sessionIdStr != null && !sessionIdStr.isEmpty()) {
                    records = AttendanceDAO.findBySessionId(Integer.parseInt(sessionIdStr));
                } else if (currentUser.isCoach()) {
                    Coach coach = CoachDAO.findByUserId(currentUser.getUserId());
                    records = (coach != null)
                            ? AttendanceDAO.findByCoachSessions(coach.getCoachId())
                            : Collections.emptyList();
                } else {
                    records = new ArrayList<>();
                    for (TrainingSession ts : TrainingSessionDAO.findAll()) {
                        records.addAll(AttendanceDAO.findBySessionId(ts.getSessionId()));
                    }
                }
                request.setAttribute("records", records);
                request.setAttribute("gymnasts", GymnastDAO.findActive());
                request.getRequestDispatcher("/WEB-INF/views/attendance/history.jsp").forward(request, response);
                break;

            case "summary":
                double overallRate = AttendanceDAO.getOverallAttendanceRate();
                List<TrainingGroup> groups = TrainingGroupDAO.findActive();
                Map<Integer, Double> groupRates = new LinkedHashMap<>();
                for (TrainingGroup g : groups) {
                    groupRates.put(g.getGroupId(), AttendanceDAO.getGroupAttendanceRate(g.getGroupId()));
                }
                request.setAttribute("overallRate", overallRate);
                request.setAttribute("groups", groups);
                request.setAttribute("groupRates", groupRates);
                request.setAttribute("presentToday", AttendanceDAO.countPresentToday());
                request.getRequestDispatcher("/WEB-INF/views/attendance/summary.jsp").forward(request, response);
                break;

            case "list":
            default:
                List<TrainingSession> sessions;
                if (currentUser.isCoach()) {
                    Coach coach = CoachDAO.findByUserId(currentUser.getUserId());
                    sessions = (coach != null)
                            ? TrainingSessionDAO.findByCoachId(coach.getCoachId())
                            : Collections.emptyList();
                } else {
                    sessions = TrainingSessionDAO.findAll();
                }
                request.setAttribute("sessions", sessions);
                request.getRequestDispatcher("/WEB-INF/views/attendance/list.jsp").forward(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User currentUser = SessionUtil.getUser(request);
        String action = request.getParameter("action");
        if (!"save".equals(action)) {
            response.sendRedirect(request.getContextPath() + "/attendance");
            return;
        }

        int sessionId = Integer.parseInt(request.getParameter("sessionId"));
        TrainingSession session = TrainingSessionDAO.findById(sessionId);
        if (session == null) {
            request.getSession().setAttribute("errorMessage", "Session not found.");
            response.sendRedirect(request.getContextPath() + "/attendance");
            return;
        }

        if (currentUser.isCoach()) {
            Coach coach = CoachDAO.findByUserId(currentUser.getUserId());
            if (coach == null || session.getCoachId() == null || session.getCoachId() != coach.getCoachId()) {
                request.getRequestDispatcher("/WEB-INF/views/error/access-denied.jsp").forward(request, response);
                return;
            }
        }

        String[] gymnastIds = request.getParameterValues("gymnastId");
        Map<Integer, String> statusMap = new LinkedHashMap<>();
        if (gymnastIds != null) {
            for (String gIdStr : gymnastIds) {
                int gId = Integer.parseInt(gIdStr);
                String status = request.getParameter("status_" + gId);
                if (status == null || (!status.equals("Present") && !status.equals("Absent"))) {
                    status = "Absent";
                }
                statusMap.put(gId, status);
            }
        }

        if (AttendanceDAO.saveBatch(sessionId, statusMap, currentUser.getUserId())) {
            ActivityLogDAO.save(currentUser.getUserId(), "RECORD_ATTENDANCE",
                    "Recorded attendance for session #" + sessionId, SessionUtil.getClientIp(request));
            request.getSession().setAttribute("successMessage", "Attendance saved successfully.");
        } else {
            request.getSession().setAttribute("errorMessage", "Failed to save attendance.");
        }
        response.sendRedirect(request.getContextPath() + "/attendance");
    }
}
