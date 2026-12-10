<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Weekly Schedule" scope="request"/>
<jsp:include page="../includes/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2">
    <div>
        <h4 class="fw-bold mb-0">Weekly Schedule</h4>
        <small class="text-muted">${weekStart} to ${weekEnd}</small>
    </div>
    <div class="d-flex gap-2">
        <a href="${pageContext.request.contextPath}/schedules?action=weekly&week=${prevWeek}" class="btn btn-outline-secondary btn-sm">
            <i class="bi bi-chevron-left"></i> Prev Week
        </a>
        <a href="${pageContext.request.contextPath}/schedules?action=weekly&week=${nextWeek}" class="btn btn-outline-secondary btn-sm">
            Next Week <i class="bi bi-chevron-right"></i>
        </a>
        <a href="${pageContext.request.contextPath}/schedules" class="btn btn-outline-primary btn-sm">All Sessions</a>
    </div>
</div>

<div class="card">
    <div class="card-body p-0">
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead>
                <tr>
                    <th>Date</th>
                    <th>Time</th>
                    <th>Group</th>
                    <th>Coach</th>
                    <th>Location</th>
                    <th>Status</th>
                </tr>
                </thead>
                <tbody>
                <c:choose>
                    <c:when test="${empty sessions}">
                        <tr><td colspan="6" class="text-center py-4 text-muted">No sessions scheduled for this week.</td></tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="s" items="${sessions}">
                            <tr>
                                <td class="fw-semibold">${s.sessionDate}</td>
                                <td>${s.startTime} - ${s.endTime}</td>
                                <td>${s.groupName}</td>
                                <td>${not empty s.coachName ? s.coachName : 'Unassigned'}</td>
                                <td>${s.location}</td>
                                <td><span class="badge ${s.status == 'Scheduled' ? 'bg-primary' : (s.status == 'Completed' ? 'bg-success' : 'bg-secondary')}">${s.status}</span></td>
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
