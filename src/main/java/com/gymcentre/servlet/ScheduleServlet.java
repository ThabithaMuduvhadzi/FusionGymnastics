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
import java.sql.Time;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

/**
 * Handles Training Schedule management, daily/weekly views, and conflict detection.
 */
public class ScheduleServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User currentUser = SessionUtil.getUser(request);
        String action = request.getParameter("action");
        if (action == null || action.isEmpty()) action = "list";

        switch (action) {
            case "add":
                request.setAttribute("mode", "add");
                request.setAttribute("groups", TrainingGroupDAO.findActive());
                request.setAttribute("coaches", CoachDAO.findActive());
                request.getRequestDispatcher("/WEB-INF/views/schedule/form.jsp").forward(request, response);
                break;

            case "edit":
                int editId = Integer.parseInt(request.getParameter("id"));
                TrainingSession session = TrainingSessionDAO.findById(editId);
                if (session == null) {
                    request.getSession().setAttribute("errorMessage", "Session not found.");
                    response.sendRedirect(request.getContextPath() + "/schedules");
                    return;
                }
                request.setAttribute("mode", "edit");
                request.setAttribute("trainingSession", session);
                request.setAttribute("groups", TrainingGroupDAO.findActive());
                request.setAttribute("coaches", CoachDAO.findActive());
                request.getRequestDispatcher("/WEB-INF/views/schedule/form.jsp").forward(request, response);
                break;

            case "weekly":
                String weekParam = request.getParameter("week");
                LocalDate refDate = (weekParam != null && !weekParam.isEmpty())
                        ? LocalDate.parse(weekParam) : LocalDate.now();
                LocalDate weekStart = refDate.with(DayOfWeek.MONDAY);
                LocalDate weekEnd = weekStart.plusDays(6);
                List<TrainingSession> weeklySessions = TrainingSessionDAO.findByDateRange(
                        Date.valueOf(weekStart), Date.valueOf(weekEnd));
                request.setAttribute("sessions", weeklySessions);
                request.setAttribute("weekStart", weekStart);
                request.setAttribute("weekEnd", weekEnd);
                request.setAttribute("prevWeek", weekStart.minusWeeks(1));
                request.setAttribute("nextWeek", weekStart.plusWeeks(1));
                request.getRequestDispatcher("/WEB-INF/views/schedule/weekly.jsp").forward(request, response);
                break;

            case "daily":
                String dateParam = request.getParameter("date");
                LocalDate targetDate = (dateParam != null && !dateParam.isEmpty())
                        ? LocalDate.parse(dateParam) : LocalDate.now();
                List<TrainingSession> dailySessions = TrainingSessionDAO.findByDate(Date.valueOf(targetDate));
                request.setAttribute("sessions", dailySessions);
                request.setAttribute("selectedDate", targetDate);
                request.getRequestDispatcher("/WEB-INF/views/schedule/daily.jsp").forward(request, response);
                break;

            case "list":
            default:
                List<TrainingSession> sessions;
                if (currentUser.isCoach()) {
                    Coach coach = CoachDAO.findByUserId(currentUser.getUserId());
                    sessions = (coach != null)
                            ? TrainingSessionDAO.findByCoachId(coach.getCoachId())
                            : java.util.Collections.emptyList();
                } else {
                    sessions = TrainingSessionDAO.findAll();
                }
                request.setAttribute("sessions", sessions);
                request.getRequestDispatcher("/WEB-INF/views/schedule/list.jsp").forward(request, response);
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
                saveOrUpdate(request, response, currentUser, "update".equals(action));
                break;

            case "delete":
                int cancelId = Integer.parseInt(request.getParameter("id"));
                if (TrainingSessionDAO.cancel(cancelId)) {
                    ActivityLogDAO.save(currentUser.getUserId(), "CANCEL_SESSION",
                            "Cancelled training session #" + cancelId, SessionUtil.getClientIp(request));
                    request.getSession().setAttribute("successMessage", "Training session cancelled.");
                } else {
                    request.getSession().setAttribute("errorMessage", "Failed to cancel session.");
                }
                response.sendRedirect(request.getContextPath() + "/schedules");
                break;

            case "complete":
                int compId = Integer.parseInt(request.getParameter("id"));
                if (TrainingSessionDAO.complete(compId)) {
                    ActivityLogDAO.save(currentUser.getUserId(), "COMPLETE_SESSION",
                            "Marked training session #" + compId + " as completed.", SessionUtil.getClientIp(request));
                    request.getSession().setAttribute("successMessage", "Training session marked as completed.");
                }
                response.sendRedirect(request.getContextPath() + "/schedules");
                break;

            default:
                response.sendRedirect(request.getContextPath() + "/schedules");
        }
    }

    private void saveOrUpdate(HttpServletRequest request, HttpServletResponse response,
                              User currentUser, boolean isUpdate) throws ServletException, IOException {

        int groupId = Integer.parseInt(request.getParameter("groupId"));
        String coachIdStr = request.getParameter("coachId");
        Integer coachId = (coachIdStr != null && !coachIdStr.isEmpty()) ? Integer.parseInt(coachIdStr) : null;
        Date sessionDate = Date.valueOf(request.getParameter("sessionDate"));

        String startStr = request.getParameter("startTime");
        if (startStr.length() == 5) startStr += ":00";
        String endStr = request.getParameter("endTime");
        if (endStr.length() == 5) endStr += ":00";

        Time startTime = Time.valueOf(startStr);
        Time endTime = Time.valueOf(endStr);
        String location = request.getParameter("location");
        String notes = request.getParameter("notes");

        TrainingSession ts = new TrainingSession();
        if (isUpdate) {
            ts.setSessionId(Integer.parseInt(request.getParameter("sessionId")));
            ts.setStatus(request.getParameter("status") != null ? request.getParameter("status") : "Scheduled");
        } else {
            ts.setStatus("Scheduled");
        }
        ts.setGroupId(groupId);
        ts.setCoachId(coachId);
        ts.setSessionDate(sessionDate);
        ts.setStartTime(startTime);
        ts.setEndTime(endTime);
        ts.setLocation(location);
        ts.setNotes(notes);

        // Validate time order
        if (!endTime.after(startTime)) {
            request.setAttribute("errorMessage", "End time must be after start time.");
            request.setAttribute("mode", isUpdate ? "edit" : "add");
            request.setAttribute("trainingSession", ts);
            request.setAttribute("groups", TrainingGroupDAO.findActive());
            request.setAttribute("coaches", CoachDAO.findActive());
            request.getRequestDispatcher("/WEB-INF/views/schedule/form.jsp").forward(request, response);
            return;
        }

        // Check scheduling conflicts for the assigned coach
        if (coachId != null) {
            Integer excludeId = isUpdate ? ts.getSessionId() : null;
            List<TrainingSession> conflicts = TrainingSessionDAO.findConflicts(
                    coachId, sessionDate, startTime, endTime, excludeId);
            if (!conflicts.isEmpty()) {
                request.setAttribute("errorMessage",
                        "Scheduling conflict detected: the selected coach already has another session at this time.");
                request.setAttribute("mode", isUpdate ? "edit" : "add");
                request.setAttribute("trainingSession", ts);
                request.setAttribute("groups", TrainingGroupDAO.findActive());
                request.setAttribute("coaches", CoachDAO.findActive());
                request.getRequestDispatcher("/WEB-INF/views/schedule/form.jsp").forward(request, response);
                return;
            }
        }

        boolean ok = isUpdate ? TrainingSessionDAO.update(ts) : TrainingSessionDAO.save(ts);
        if (ok) {
            ActivityLogDAO.save(currentUser.getUserId(),
                    isUpdate ? "UPDATE_SESSION" : "CREATE_SESSION",
                    (isUpdate ? "Updated" : "Created") + " training session on " + sessionDate,
                    SessionUtil.getClientIp(request));
            request.getSession().setAttribute("successMessage",
                    "Training session " + (isUpdate ? "updated" : "created") + " successfully.");
        } else {
            request.getSession().setAttribute("errorMessage", "Failed to save training session.");
        }
        response.sendRedirect(request.getContextPath() + "/schedules");
    }
}
