package com.gymcentre.util;

import com.gymcentre.model.*;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;

import java.awt.Color;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.util.List;

/**
 * Utility class for exporting reports to PDF (using OpenPDF) and CSV.
 */
public class ReportExportUtil {

    private static final Font TITLE_FONT = new Font(Font.HELVETICA, 16, Font.BOLD, new Color(26, 28, 61));
    private static final Font HEADER_FONT = new Font(Font.HELVETICA, 10, Font.BOLD, Color.WHITE);
    private static final Font CELL_FONT = new Font(Font.HELVETICA, 9, Font.NORMAL, Color.BLACK);

    public static void exportGymnastsPDF(OutputStream out, List<Gymnast> gymnasts) throws Exception {
        Document doc = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(doc, out);
        doc.open();
        doc.add(new Paragraph("Gymnast Registration Report", TITLE_FONT));
        doc.add(new Paragraph(" "));

        PdfPTable table = createTable(new String[]{"ID", "Full Name", "Gender", "Skill Level", "Email", "Phone", "Status"});
        for (Gymnast g : gymnasts) {
            addCell(table, String.valueOf(g.getGymnastId()));
            addCell(table, g.getFullName());
            addCell(table, safe(g.getGender()));
            addCell(table, safe(g.getSkillLevel()));
            addCell(table, safe(g.getEmail()));
            addCell(table, safe(g.getPhone()));
            addCell(table, g.isActive() ? "Active" : "Inactive");
        }
        doc.add(table);
        doc.close();
    }

    public static void exportGymnastsCSV(PrintWriter out, List<Gymnast> gymnasts) {
        out.println("ID,Full Name,Gender,Skill Level,Email,Phone,Enrollment Date,Status");
        for (Gymnast g : gymnasts) {
            out.printf("%d,%s,%s,%s,%s,%s,%s,%s%n",
                    g.getGymnastId(), csv(g.getFullName()), csv(g.getGender()),
                    csv(g.getSkillLevel()), csv(g.getEmail()), csv(g.getPhone()),
                    g.getEnrollmentDate() != null ? g.getEnrollmentDate().toString() : "",
                    g.isActive() ? "Active" : "Inactive");
        }
    }

    public static void exportCoachesPDF(OutputStream out, List<Coach> coaches) throws Exception {
        Document doc = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(doc, out);
        doc.open();
        doc.add(new Paragraph("Coaches Report", TITLE_FONT));
        doc.add(new Paragraph(" "));

        PdfPTable table = createTable(new String[]{"ID", "Full Name", "Specialization", "Email", "Phone", "Hire Date", "Status"});
        for (Coach c : coaches) {
            addCell(table, String.valueOf(c.getCoachId()));
            addCell(table, c.getFullName());
            addCell(table, safe(c.getSpecialization()));
            addCell(table, safe(c.getEmail()));
            addCell(table, safe(c.getPhone()));
            addCell(table, c.getHireDate() != null ? c.getHireDate().toString() : "");
            addCell(table, c.isActive() ? "Active" : "Inactive");
        }
        doc.add(table);
        doc.close();
    }

    public static void exportCoachesCSV(PrintWriter out, List<Coach> coaches) {
        out.println("ID,Full Name,Specialization,Email,Phone,Hire Date,Status");
        for (Coach c : coaches) {
            out.printf("%d,%s,%s,%s,%s,%s,%s%n",
                    c.getCoachId(), csv(c.getFullName()), csv(c.getSpecialization()),
                    csv(c.getEmail()), csv(c.getPhone()),
                    c.getHireDate() != null ? c.getHireDate().toString() : "",
                    c.isActive() ? "Active" : "Inactive");
        }
    }

    public static void exportMembershipsPDF(OutputStream out, List<Membership> memberships) throws Exception {
        Document doc = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(doc, out);
        doc.open();
        doc.add(new Paragraph("Membership Report", TITLE_FONT));
        doc.add(new Paragraph(" "));

        PdfPTable table = createTable(new String[]{"ID", "Gymnast", "Type", "Start Date", "End Date", "Fee (ZAR)", "Status"});
        for (Membership m : memberships) {
            addCell(table, String.valueOf(m.getMembershipId()));
            addCell(table, safe(m.getGymnastName()));
            addCell(table, safe(m.getMembershipType()));
            addCell(table, m.getStartDate() != null ? m.getStartDate().toString() : "");
            addCell(table, m.getEndDate() != null ? m.getEndDate().toString() : "");
            addCell(table, String.format("%.2f", m.getFee()));
            addCell(table, safe(m.getStatus()));
        }
        doc.add(table);
        doc.close();
    }

    public static void exportMembershipsCSV(PrintWriter out, List<Membership> memberships) {
        out.println("ID,Gymnast,Type,Start Date,End Date,Fee,Status");
        for (Membership m : memberships) {
            out.printf("%d,%s,%s,%s,%s,%.2f,%s%n",
                    m.getMembershipId(), csv(m.getGymnastName()), csv(m.getMembershipType()),
                    m.getStartDate() != null ? m.getStartDate().toString() : "",
                    m.getEndDate() != null ? m.getEndDate().toString() : "",
                    m.getFee(), csv(m.getStatus()));
        }
    }

    public static void exportAttendancePDF(OutputStream out, List<Attendance> records) throws Exception {
        Document doc = new Document(PageSize.A4);
        PdfWriter.getInstance(doc, out);
        doc.open();
        doc.add(new Paragraph("Attendance Report", TITLE_FONT));
        doc.add(new Paragraph(" "));

        PdfPTable table = createTable(new String[]{"Gymnast", "Session", "Status", "Recorded At"});
        for (Attendance a : records) {
            addCell(table, safe(a.getGymnastName()));
            addCell(table, a.getSessionInfo() != null ? a.getSessionInfo() : "Session #" + a.getSessionId());
            addCell(table, safe(a.getStatus()));
            addCell(table, a.getRecordedAt() != null ? a.getRecordedAt().toString() : "");
        }
        doc.add(table);
        doc.close();
    }

    public static void exportAttendanceCSV(PrintWriter out, List<Attendance> records) {
        out.println("Gymnast,Session,Status,Recorded At");
        for (Attendance a : records) {
            out.printf("%s,%s,%s,%s%n",
                    csv(a.getGymnastName()),
                    csv(a.getSessionInfo() != null ? a.getSessionInfo() : "Session #" + a.getSessionId()),
                    csv(a.getStatus()),
                    a.getRecordedAt() != null ? a.getRecordedAt().toString() : "");
        }
    }

    private static PdfPTable createTable(String[] headers) {
        PdfPTable table = new PdfPTable(headers.length);
        table.setWidthPercentage(100);
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, HEADER_FONT));
            cell.setBackgroundColor(new Color(78, 115, 223));
            cell.setPadding(6);
            table.addCell(cell);
        }
        return table;
    }

    private static void addCell(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, CELL_FONT));
        cell.setPadding(5);
        table.addCell(cell);
    }

    private static String safe(String s) {
        return s != null ? s : "";
    }

    private static String csv(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
}
