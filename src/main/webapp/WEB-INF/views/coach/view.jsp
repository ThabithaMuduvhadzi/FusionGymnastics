<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Coach Profile" scope="request"/>
<jsp:include page="../includes/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h4 class="fw-bold mb-0">${coach.fullName}</h4>
    <div class="d-flex gap-2">
        <c:if test="${currentUser.role == 'ADMIN'}">
            <a href="${pageContext.request.contextPath}/coaches?action=edit&id=${coach.coachId}" class="btn btn-primary btn-sm">
                <i class="bi bi-pencil me-1"></i> Edit
            </a>
        </c:if>
        <a href="${pageContext.request.contextPath}/coaches" class="btn btn-outline-secondary btn-sm">
            <i class="bi bi-arrow-left me-1"></i> Back
        </a>
    </div>
</div>

<div class="row g-4">
    <div class="col-md-6">
        <div class="card h-100">
            <div class="card-header">Coach Details</div>
            <div class="card-body">
                <table class="table table-borderless mb-0">
                    <tr><th class="text-muted">Full Name</th><td>${coach.fullName}</td></tr>
                    <tr><th class="text-muted">Specialization</th><td>${coach.specialization}</td></tr>
                    <tr><th class="text-muted">Email</th><td>${coach.email}</td></tr>
                    <tr><th class="text-muted">Phone</th><td>${coach.phone}</td></tr>
                    <tr><th class="text-muted">Date of Birth</th><td>${coach.dateOfBirth}</td></tr>
                    <tr><th class="text-muted">Hire Date</th><td>${coach.hireDate}</td></tr>
                    <tr><th class="text-muted">Linked Account</th><td>${not empty coach.username ? coach.username : 'None'}</td></tr>
                    <tr><th class="text-muted">Status</th><td><span class="badge ${coach.active ? 'bg-success' : 'bg-secondary'}">${coach.active ? 'Active' : 'Inactive'}</span></td></tr>
                </table>
            </div>
        </div>
    </div>

    <div class="col-md-6">
        <div class="card h-100">
            <div class="card-header">Assigned Training Groups</div>
            <div class="card-body">
                <c:choose>
                    <c:when test="${empty assignedGroups}">
                        <p class="text-muted mb-0">No training groups assigned yet.</p>
                    </c:when>
                    <c:otherwise>
                        <ul class="list-group list-group-flush">
                            <c:forEach var="g" items="${assignedGroups}">
                                <li class="list-group-item d-flex justify-content-between align-items-center px-0">
                                    <a href="${pageContext.request.contextPath}/groups?action=view&id=${g.groupId}" class="text-decoration-none fw-semibold">
                                        ${g.groupName}
                                    </a>
                                    <span class="badge bg-info text-dark">${g.skillLevel}</span>
                                </li>
                            </c:forEach>
                        </ul>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</div>

<jsp:include page="../includes/footer.jsp"/>
