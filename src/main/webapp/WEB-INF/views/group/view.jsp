<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Group Details" scope="request"/>
<jsp:include page="../includes/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3">
    <div>
        <h4 class="fw-bold mb-0">${group.groupName}</h4>
        <span class="badge bg-info text-dark">${group.skillLevel}</span>
        <span class="badge ${group.active ? 'bg-success' : 'bg-secondary'}">${group.active ? 'Active' : 'Inactive'}</span>
    </div>
    <a href="${pageContext.request.contextPath}/groups" class="btn btn-outline-secondary btn-sm">
        <i class="bi bi-arrow-left me-1"></i> Back to List
    </a>
</div>

<p class="text-muted">${group.description}</p>

<div class="row g-4">
    <!-- Gymnasts in Group -->
    <div class="col-md-7">
        <div class="card">
            <div class="card-header d-flex justify-content-between align-items-center">
                <span>Gymnasts (${groupGymnasts.size()} / ${group.maxCapacity})</span>
            </div>
            <div class="card-body">
                <c:if test="${currentUser.role == 'ADMIN'}">
                    <form action="${pageContext.request.contextPath}/groups" method="post" class="row g-2 mb-3">
                        <input type="hidden" name="action" value="assign-gymnast">
                        <input type="hidden" name="groupId" value="${group.groupId}">
                        <div class="col-9">
                            <select name="gymnastId" class="form-select form-select-sm" required>
                                <option value="">-- Select Gymnast to Assign --</option>
                                <c:forEach var="ag" items="${availableGymnasts}">
                                    <option value="${ag.gymnastId}">${ag.fullName} (${ag.skillLevel})</option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="col-3">
                            <button type="submit" class="btn btn-primary btn-sm w-100">Assign</button>
                        </div>
                    </form>
                </c:if>

                <table class="table table-sm table-hover mb-0">
                    <thead><tr><th>Name</th><th>Skill Level</th><th class="text-end">Action</th></tr></thead>
                    <tbody>
                    <c:choose>
                        <c:when test="${empty groupGymnasts}">
                            <tr><td colspan="3" class="text-center text-muted py-3">No gymnasts assigned.</td></tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="gg" items="${groupGymnasts}">
                                <tr>
                                    <td><a href="${pageContext.request.contextPath}/gymnasts?action=view&id=${gg.gymnastId}">${gg.fullName}</a></td>
                                    <td>${gg.skillLevel}</td>
                                    <td class="text-end">
                                        <c:if test="${currentUser.role == 'ADMIN'}">
                                            <form action="${pageContext.request.contextPath}/groups" method="post" class="d-inline">
                                                <input type="hidden" name="action" value="remove-gymnast">
                                                <input type="hidden" name="groupId" value="${group.groupId}">
                                                <input type="hidden" name="gymnastId" value="${gg.gymnastId}">
                                                <button type="submit" class="btn btn-sm btn-outline-danger">Remove</button>
                                            </form>
                                        </c:if>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <!-- Coaches in Group -->
    <div class="col-md-5">
        <div class="card">
            <div class="card-header">Assigned Coaches (${groupCoaches.size()})</div>
            <div class="card-body">
                <c:if test="${currentUser.role == 'ADMIN'}">
                    <form action="${pageContext.request.contextPath}/groups" method="post" class="row g-2 mb-3">
                        <input type="hidden" name="action" value="assign-coach">
                        <input type="hidden" name="groupId" value="${group.groupId}">
                        <div class="col-8">
                            <select name="coachId" class="form-select form-select-sm" required>
                                <option value="">-- Select Coach --</option>
                                <c:forEach var="ac" items="${availableCoaches}">
                                    <option value="${ac.coachId}">${ac.fullName}</option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="col-4">
                            <button type="submit" class="btn btn-primary btn-sm w-100">Assign</button>
                        </div>
                    </form>
                </c:if>

                <table class="table table-sm table-hover mb-0">
                    <thead><tr><th>Name</th><th>Specialization</th><th class="text-end">Action</th></tr></thead>
                    <tbody>
                    <c:choose>
                        <c:when test="${empty groupCoaches}">
                            <tr><td colspan="3" class="text-center text-muted py-3">No coaches assigned.</td></tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="gc" items="${groupCoaches}">
                                <tr>
                                    <td><a href="${pageContext.request.contextPath}/coaches?action=view&id=${gc.coachId}">${gc.fullName}</a></td>
                                    <td>${gc.specialization}</td>
                                    <td class="text-end">
                                        <c:if test="${currentUser.role == 'ADMIN'}">
                                            <form action="${pageContext.request.contextPath}/groups" method="post" class="d-inline">
                                                <input type="hidden" name="action" value="remove-coach">
                                                <input type="hidden" name="groupId" value="${group.groupId}">
                                                <input type="hidden" name="coachId" value="${gc.coachId}">
                                                <button type="submit" class="btn btn-sm btn-outline-danger">Remove</button>
                                            </form>
                                        </c:if>
                                    </td>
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
