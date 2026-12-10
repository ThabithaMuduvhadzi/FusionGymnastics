<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Membership Report" scope="request"/>
<jsp:include page="../includes/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2">
    <h4 class="fw-bold mb-0">Membership Report</h4>
    <div class="d-flex gap-2">
        <a href="${pageContext.request.contextPath}/reports?action=export-pdf&type=memberships" class="btn btn-danger btn-sm">
            <i class="bi bi-file-earmark-pdf me-1"></i> Export PDF
        </a>
        <a href="${pageContext.request.contextPath}/reports?action=export-csv&type=memberships" class="btn btn-success btn-sm">
            <i class="bi bi-file-earmark-spreadsheet me-1"></i> Export CSV
        </a>
        <a href="${pageContext.request.contextPath}/reports" class="btn btn-outline-secondary btn-sm">Back</a>
    </div>
</div>

<div class="row g-3 mb-4">
    <div class="col-md-3">
        <div class="card stat-card card-success"><div class="card-body"><div class="stat-label text-success">Active</div><div class="stat-value">${activeCount}</div></div></div>
    </div>
    <div class="col-md-3">
        <div class="card stat-card card-warning"><div class="card-body"><div class="stat-label text-warning">Expiring (30d)</div><div class="stat-value">${expiringCount}</div></div></div>
    </div>
    <div class="col-md-3">
        <div class="card stat-card card-secondary"><div class="card-body"><div class="stat-label text-muted">Expired</div><div class="stat-value">${expiredCount}</div></div></div>
    </div>
    <div class="col-md-3">
        <div class="card stat-card card-primary"><div class="card-body"><div class="stat-label text-primary">Total Fees</div><div class="stat-value">R <fmt:formatNumber value="${totalRevenue}" maxFractionDigits="0"/></div></div></div>
    </div>
</div>

<div class="card">
    <div class="card-body p-0">
        <table class="table table-striped mb-0">
            <thead><tr><th>Gymnast</th><th>Type</th><th>Start</th><th>End</th><th>Fee</th><th>Status</th></tr></thead>
            <tbody>
            <c:forEach var="m" items="${memberships}">
                <tr>
                    <td class="fw-semibold">${m.gymnastName}</td>
                    <td>${m.membershipType}</td>
                    <td>${m.startDate}</td>
                    <td>${m.endDate}</td>
                    <td>R <fmt:formatNumber value="${m.fee}" minFractionDigits="2" maxFractionDigits="2"/></td>
                    <td><span class="badge ${m.status == 'Active' ? 'bg-success' : 'bg-secondary'}">${m.status}</span></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="../includes/footer.jsp"/>
