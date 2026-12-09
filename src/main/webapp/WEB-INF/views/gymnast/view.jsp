<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Gymnast Profile" scope="request"/>
<jsp:include page="../includes/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h4 class="fw-bold mb-0">${gymnast.fullName}</h4>
    <div class="d-flex gap-2">
        <c:if test="${currentUser.role == 'ADMIN'}">
            <a href="${pageContext.request.contextPath}/gymnasts?action=edit&id=${gymnast.gymnastId}" class="btn btn-primary btn-sm">
                <i class="bi bi-pencil me-1"></i> Edit
            </a>
        </c:if>
        <a href="${pageContext.request.contextPath}/gymnasts" class="btn btn-outline-secondary btn-sm">
            <i class="bi bi-arrow-left me-1"></i> Back
        </a>
    </div>
</div>

<div class="row g-4">
    <div class="col-md-6">
        <div class="card h-100">
            <div class="card-header">Personal Details</div>
            <div class="card-body">
                <table class="table table-borderless mb-0">
                    <tr><th class="w-40 text-muted">Full Name</th><td>${gymnast.fullName}</td></tr>
                    <tr><th class="text-muted">Date of Birth</th><td>${gymnast.dateOfBirth}</td></tr>
                    <tr><th class="text-muted">Gender</th><td>${gymnast.gender}</td></tr>
                    <tr><th class="text-muted">Skill Level</th><td><span class="badge bg-info text-dark">${gymnast.skillLevel}</span></td></tr>
                    <tr><th class="text-muted">Email</th><td>${gymnast.email}</td></tr>
                    <tr><th class="text-muted">Phone</th><td>${gymnast.phone}</td></tr>
                    <tr><th class="text-muted">Address</th><td>${gymnast.address}</td></tr>
                    <tr><th class="text-muted">Emergency Contact</th><td>${gymnast.emergencyContactName} (${gymnast.emergencyContactPhone})</td></tr>
                    <tr><th class="text-muted">Enrolled Date</th><td>${gymnast.enrollmentDate}</td></tr>
                    <tr><th class="text-muted">Status</th><td><span class="badge ${gymnast.active ? 'bg-success' : 'bg-secondary'}">${gymnast.active ? 'Active' : 'Inactive'}</span></td></tr>
                    <tr><th class="text-muted">Notes</th><td>${gymnast.notes}</td></tr>
                </table>
            </div>
        </div>
    </div>

    <div class="col-md-6">
        <div class="card mb-4">
            <div class="card-header">Assigned Training Groups</div>
            <div class="card-body">
                <c:choose>
                    <c:when test="${empty groups}">
                        <p class="text-muted mb-0">Not assigned to any training group.</p>
                    </c:when>
                    <c:otherwise>
                        <ul class="list-group list-group-flush">
                            <c:forEach var="grp" items="${groups}">
                                <li class="list-group-item d-flex justify-content-between align-items-center px-0">
                                    <a href="${pageContext.request.contextPath}/groups?action=view&id=${grp.groupId}" class="text-decoration-none fw-semibold">
                                        ${grp.groupName}
                                    </a>
                                    <span class="badge bg-primary">${grp.skillLevel}</span>
                                </li>
                            </c:forEach>
                        </ul>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

        <div class="card">
            <div class="card-header">Memberships</div>
            <div class="card-body p-0">
                <table class="table table-sm mb-0">
                    <thead><tr><th>Type</th><th>Start</th><th>End</th><th>Status</th></tr></thead>
                    <tbody>
                    <c:choose>
                        <c:when test="${empty memberships}">
                            <tr><td colspan="4" class="text-center text-muted py-3">No membership records.</td></tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="m" items="${memberships}">
                                <tr>
                                    <td>${m.membershipType}</td>
                                    <td>${m.startDate}</td>
                                    <td>${m.endDate}</td>
                                    <td><span class="badge ${m.status == 'Active' ? 'bg-success' : 'bg-secondary'}">${m.status}</span></td>
                                </tr>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<jsp:include page="../includes/footer.jsp"/>
