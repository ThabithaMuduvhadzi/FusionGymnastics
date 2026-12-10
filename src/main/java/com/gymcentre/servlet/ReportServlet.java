package com.gymcentre.servlet;

import com.gymcentre.dao.*;
import com.gymcentre.model.*;
import com.gymcentre.util.ReportExportUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

/**
 * Handles reports, analytics, and PDF/CSV exports (ADMIN only).
 */
public class ReportServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if (action == null || action.isEmpty()) action = "index";

        try {
            switch (action) {
                case "gymnasts":
                    request.setAttribute("gymnasts", GymnastDAO.findAll());
                    request.getRequestDispatcher("/WEB-INF/views/report/gymnasts.jsp").forward(request, response);
                    break;

                case "coaches":
                    List<Coach> coaches = CoachDAO.findAll();
                    Map<Integer, List<TrainingGroup>> coachGroups = new HashMap<>();
                    for (Coach c : coaches) {
                        coachGroups.put(c.getCoachId(), TrainingGroupDAO.findByCoachId(c.getCoachId()));
                    }
                    request.setAttribute("coaches", coaches);
                    request.setAttribute("coachGroups", coachGroups);
                    request.getRequestDispatcher("/WEB-INF/views/report/coaches.jsp").forward(request, response);
                    break;

                case "groups":
                    request.setAttribute("groups", TrainingGroupDAO.findAll());
                    request.getRequestDispatcher("/WEB-INF/views/report/groups.jsp").forward(request, response);
                    break;

                case "attendance":
                    List<TrainingGroup> groups = TrainingGroupDAO.findActive();
                    Map<Integer, Double> groupRates = new LinkedHashMap<>();
                    for (TrainingGroup g : groups) {
                        groupRates.put(g.getGroupId(), AttendanceDAO.getGroupAttendanceRate(g.getGroupId()));
                    }
                    request.setAttribute("overallRate", AttendanceDAO.getOverallAttendanceRate());
                    request.setAttribute("groups", groups);
                    request.setAttribute("groupRates", groupRates);
                    request.getRequestDispatcher("/WEB-INF/views/report/attendance.jsp").forward(request, response);
                    break;

                case "memberships":
                    List<Membership> memberships = MembershipDAO.findAll();
                    double totalRevenue = 0;
                    int activeCount = 0;
                    int expiredCount = 0;
                    for (Membership m : memberships) {
                        totalRevenue += m.getFee();
                        if ("Active".equals(m.getStatus())) activeCount++;
                        else if ("Expired".equals(m.getStatus())) expiredCount++;
                    }
                    request.setAttribute("memberships", memberships);
                    request.setAttribute("totalRevenue", totalRevenue);
                    request.setAttribute("activeCount", activeCount);
                    request.setAttribute("expiredCount", expiredCount);
                    request.setAttribute("expiringCount", MembershipDAO.countExpiringSoon(30));
                    request.getRequestDispatcher("/WEB-INF/views/report/memberships.jsp").forward(request, response);
                    break;

                case "monthly":
                    String yearStr = request.getParameter("year");
                    int year = (yearStr != null && !yearStr.isEmpty())
                            ? Integer.parseInt(yearStr) : LocalDate.now().getYear();
                    request.setAttribute("year", year);
                    request.setAttribute("monthlyData", GymnastDAO.getMonthlyRegistrations(year));
                    request.getRequestDispatcher("/WEB-INF/views/report/monthly.jsp").forward(request, response);
                    break;

                case "export-pdf":
                    exportPdf(request, response);
                    break;

                case "export-csv":
                    exportCsv(request, response);
                    break;

                case "index":
                default:
                    request.getRequestDispatcher("/WEB-INF/views/report/index.jsp").forward(request, response);
                    break;
            }
        } catch (Exception e) {
            throw new ServletException("Error generating report", e);
        }
    }

    private void exportPdf(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String type = request.getParameter("type");
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=" + type + "-report.pdf");

        switch (type) {
            case "gymnasts":
                ReportExportUtil.exportGymnastsPDF(response.getOutputStream(), GymnastDAO.findAll());
                break;
            case "coaches":
                ReportExportUtil.exportCoachesPDF(response.getOutputStream(), CoachDAO.findAll());
                break;
            case "memberships":
                ReportExportUtil.exportMembershipsPDF(response.getOutputStream(), MembershipDAO.findAll());
                break;
            case "attendance":
                List<Attendance> allAtt = new ArrayList<>();
                for (TrainingSession s : TrainingSessionDAO.findAll()) {
                    allAtt.addAll(AttendanceDAO.findBySessionId(s.getSessionId()));
                }
                ReportExportUtil.exportAttendancePDF(response.getOutputStream(), allAtt);
                break;
            default:
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Unknown report type");
        }
    }

    private void exportCsv(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String type = request.getParameter("type");
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=" + type + "-report.csv");

        switch (type) {
            case "gymnasts":
                ReportExportUtil.exportGymnastsCSV(response.getWriter(), GymnastDAO.findAll());
                break;
            case "coaches":
                ReportExportUtil.exportCoachesCSV(response.getWriter(), CoachDAO.findAll());
                break;
            case "memberships":
                ReportExportUtil.exportMembershipsCSV(response.getWriter(), MembershipDAO.findAll());
                break;
            case "attendance":
                List<Attendance> allAtt = new ArrayList<>();
                for (TrainingSession s : TrainingSessionDAO.findAll()) {
                    allAtt.addAll(AttendanceDAO.findBySessionId(s.getSessionId()));
                }
                ReportExportUtil.exportAttendanceCSV(response.getWriter(), allAtt);
                break;
            default:
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Unknown report type");
        }
    }
}
