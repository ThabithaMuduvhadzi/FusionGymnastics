<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Reports & Analytics" scope="request"/>
<jsp:include page="../includes/header.jsp"/>

<div class="mb-4">
    <h4 class="fw-bold mb-0">Reports &amp; Analytics</h4>
    <small class="text-muted">Generate operational reports and export to PDF or CSV</small>
</div>

<div class="row g-4">
    <div class="col-md-4">
        <div class="card h-100">
            <div class="card-body">
                <h5 class="fw-bold text-primary"><i class="bi bi-people me-2"></i>Gymnast Report</h5>
                <p class="text-muted small">Complete list of registered gymnasts, skill levels, and active statuses.</p>
                <a href="${pageContext.request.contextPath}/reports?action=gymnasts" class="btn btn-primary btn-sm">View Report</a>
            </div>
        </div>
    </div>
    <div class="col-md-4">
        <div class="card h-100">
            <div class="card-body">
                <h5 class="fw-bold text-success"><i class="bi bi-person-badge me-2"></i>Coach Report</h5>
                <p class="text-muted small">Coaching staff directory with specializations and assigned groups.</p>
                <a href="${pageContext.request.contextPath}/reports?action=coaches" class="btn btn-success btn-sm">View Report</a>
            </div>
        </div>
    </div>
    <div class="col-md-4">
        <div class="card h-100">
            <div class="card-body">
                <h5 class="fw-bold text-info"><i class="bi bi-collection me-2"></i>Training Group Report</h5>
                <p class="text-muted small">Group capacities, current enrolment counts, and assigned coaches.</p>
                <a href="${pageContext.request.contextPath}/reports?action=groups" class="btn btn-info btn-sm text-white">View Report</a>
            </div>
        </div>
    </div>
    <div class="col-md-4">
        <div class="card h-100">
            <div class="card-body">
                <h5 class="fw-bold text-warning"><i class="bi bi-clipboard-check me-2"></i>Attendance Report</h5>
                <p class="text-muted small">Overall attendance rates and group-by-group attendance breakdown.</p>
                <a href="${pageContext.request.contextPath}/reports?action=attendance" class="btn btn-warning btn-sm">View Report</a>
            </div>
        </div>
    </div>
    <div class="col-md-4">
        <div class="card h-100">
            <div class="card-body">
                <h5 class="fw-bold text-danger"><i class="bi bi-card-checklist me-2"></i>Membership Report</h5>
                <p class="text-muted small">Active, expired, and expiring memberships along with fee totals.</p>
                <a href="${pageContext.request.contextPath}/reports?action=memberships" class="btn btn-danger btn-sm">View Report</a>
            </div>
        </div>
    </div>
    <div class="col-md-4">
        <div class="card h-100">
            <div class="card-body">
                <h5 class="fw-bold text-secondary"><i class="bi bi-graph-up me-2"></i>Monthly Registrations</h5>
                <p class="text-muted small">Month-by-month gymnast registration statistics for a selected year.</p>
                <a href="${pageContext.request.contextPath}/reports?action=monthly" class="btn btn-secondary btn-sm">View Report</a>
            </div>
        </div>
    </div>
</div>

<jsp:include page="../includes/footer.jsp"/>
