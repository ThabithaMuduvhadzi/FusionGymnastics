<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Attendance Report" scope="request"/>
<jsp:include page="../includes/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2">
    <h4 class="fw-bold mb-0">Attendance Report</h4>
    <div class="d-flex gap-2">
        <a href="${pageContext.request.contextPath}/reports?action=export-pdf&type=attendance" class="btn btn-danger btn-sm">
            <i class="bi bi-file-earmark-pdf me-1"></i> Export PDF
        </a>
        <a href="${pageContext.request.contextPath}/reports?action=export-csv&type=attendance" class="btn btn-success btn-sm">
            <i class="bi bi-file-earmark-spreadsheet me-1"></i> Export CSV
        </a>
        <a href="${pageContext.request.contextPath}/reports" class="btn btn-outline-secondary btn-sm">Back</a>
    </div>
</div>

<div class="card stat-card card-success mb-4">
    <div class="card-body">
        <div class="stat-label text-success">Overall Centre Attendance Rate</div>
        <div class="stat-value"><fmt:formatNumber value="${overallRate}" maxFractionDigits="1"/>%</div>
    </div>
</div>

<div class="card">
    <div class="card-header">Attendance Rate by Group</div>
    <div class="card-body p-0">
        <table class="table table-striped mb-0">
            <thead><tr><th>Group</th><th>Skill Level</th><th>Attendance Rate</th></tr></thead>
            <tbody>
            <c:forEach var="g" items="${groups}">
                <tr>
                    <td class="fw-semibold">${g.groupName}</td>
                    <td>${g.skillLevel}</td>
                    <td><fmt:formatNumber value="${groupRates[g.groupId]}" maxFractionDigits="1"/>%</td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="../includes/footer.jsp"/>
