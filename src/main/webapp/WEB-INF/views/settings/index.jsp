<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="System Settings" scope="request"/>
<jsp:include page="../includes/header.jsp"/>

<div class="mb-4">
    <h4 class="fw-bold mb-0">System Settings</h4>
    <small class="text-muted">Manage user accounts, centre information, and audit logs</small>
</div>

<div class="row g-4">
    <div class="col-md-4">
        <div class="card h-100">
            <div class="card-body">
                <h5 class="fw-bold text-primary"><i class="bi bi-person-gear me-2"></i>User Accounts</h5>
                <p class="text-muted small">Create, edit, and manage Administrator and Coach user accounts.</p>
                <a href="${pageContext.request.contextPath}/users" class="btn btn-primary btn-sm">Manage Users</a>
            </div>
        </div>
    </div>
    <div class="col-md-4">
        <div class="card h-100">
            <div class="card-body">
                <h5 class="fw-bold text-success"><i class="bi bi-building me-2"></i>Centre Information</h5>
                <p class="text-muted small">Update gymnastics centre name, address, phone, email, and website.</p>
                <a href="${pageContext.request.contextPath}/settings?action=centre" class="btn btn-success btn-sm">Edit Info</a>
            </div>
        </div>
    </div>
    <div class="col-md-4">
        <div class="card h-100">
            <div class="card-body">
                <h5 class="fw-bold text-info"><i class="bi bi-journal-text me-2"></i>Activity Logs</h5>
                <p class="text-muted small">Review system audit logs of logins, creations, updates, and deletions.</p>
                <a href="${pageContext.request.contextPath}/settings?action=logs" class="btn btn-info btn-sm text-white">View Logs</a>
            </div>
        </div>
    </div>
</div>

<jsp:include page="../includes/footer.jsp"/>
