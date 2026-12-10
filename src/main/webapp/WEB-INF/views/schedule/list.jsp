<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Training Schedules" scope="request"/>
<jsp:include page="../includes/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2">
    <div>
        <h4 class="fw-bold mb-0">Training Schedules</h4>
        <small class="text-muted">View and manage training sessions</small>
    </div>
    <div class="d-flex gap-2">
        <a href="${pageContext.request.contextPath}/schedules?action=daily" class="btn btn-outline-info btn-sm">
            <i class="bi bi-calendar-day me-1"></i> Daily View
        </a>
        <a href="${pageContext.request.contextPath}/schedules?action=weekly" class="btn btn-outline-info btn-sm">
            <i class="bi bi-calendar-week me-1"></i> Weekly View
        </a>
        <c:if test="${currentUser.role == 'ADMIN'}">
            <a href="${pageContext.request.contextPath}/schedules?action=add" class="btn btn-primary btn-sm">
                <i class="bi bi-plus-lg me-1"></i> New Session
            </a>
        </c:if>
    </div>
</div>

<div class="card">
    <div class="card-body p-0">
        <div class="table-responsive">
            <table class="table table-hover table-striped align-middle mb-0">
                <thead>
                <tr>
                    <th>Date</th>
                    <th>Time</th>
                    <th>Group</th>
                    <th>Coach</th>
                    <th>Location</th>
                    <th>Status</th>
                    <th class="text-end">Actions</th>
                </tr>
                </thead>
                <tbody>
                <c:choose>
                    <c:when test="${empty sessions}">
                        <tr><td colspan="7" class="text-center py-4 text-muted">No training sessions found.</td></tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="s" items="${sessions}">
                            <tr>
                                <td class="fw-semibold">${s.sessionDate}</td>
                                <td>${s.startTime} - ${s.endTime}</td>
                                <td>${s.groupName}</td>
                                <td>${not empty s.coachName ? s.coachName : 'Unassigned'}</td>
                                <td>${s.location}</td>
                                <td>
                                    <span class="badge ${s.status == 'Scheduled' ? 'bg-primary' : (s.status == 'Completed' ? 'bg-success' : 'bg-secondary')}">
                                        ${s.status}
                                    </span>
                                </td>
                                <td class="text-end">
                                    <a href="${pageContext.request.contextPath}/attendance?action=record&sessionId=${s.sessionId}"
                                       class="btn btn-sm btn-outline-success" title="Record Attendance">
                                        <i class="bi bi-clipboard-check"></i>
                                    </a>
                                    <c:if test="${currentUser.role == 'ADMIN'}">
                                        <a href="${pageContext.request.contextPath}/schedules?action=edit&id=${s.sessionId}"
                                           class="btn btn-sm btn-outline-primary" title="Edit">
                                            <i class="bi bi-pencil"></i>
                                        </a>
                                        <c:if test="${s.status == 'Scheduled'}">
                                            <form action="${pageContext.request.contextPath}/schedules" method="post" class="d-inline">
                                                <input type="hidden" name="action" value="complete">
                                                <input type="hidden" name="id" value="${s.sessionId}">
                                                <button type="submit" class="btn btn-sm btn-outline-info" title="Mark Completed">
                                                    <i class="bi bi-check2-circle"></i>
                                                </button>
                                            </form>
                                            <form action="${pageContext.request.contextPath}/schedules" method="post" class="d-inline"
                                                  data-confirm="Cancel this training session?">
                                                <input type="hidden" name="action" value="delete">
                                                <input type="hidden" name="id" value="${s.sessionId}">
                                                <button type="submit" class="btn btn-sm btn-outline-danger" title="Cancel Session">
                                                    <i class="bi bi-x-circle"></i>
                                                </button>
                                            </form>
                                        </c:if>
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

<jsp:include page="../includes/footer.jsp"/>
