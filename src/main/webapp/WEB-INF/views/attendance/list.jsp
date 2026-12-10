<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Attendance" scope="request"/>
<jsp:include page="../includes/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2">
    <div>
        <h4 class="fw-bold mb-0">Attendance Management</h4>
        <small class="text-muted">Select a training session to record or view attendance</small>
    </div>
    <div class="d-flex gap-2">
        <a href="${pageContext.request.contextPath}/attendance?action=history" class="btn btn-outline-info btn-sm">
            <i class="bi bi-clock-history me-1"></i> History
        </a>
        <a href="${pageContext.request.contextPath}/attendance?action=summary" class="btn btn-outline-primary btn-sm">
            <i class="bi bi-pie-chart me-1"></i> Summary
        </a>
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
                    <th>Training Group</th>
                    <th>Coach</th>
                    <th>Location</th>
                    <th>Status</th>
                    <th class="text-end">Action</th>
                </tr>
                </thead>
                <tbody>
                <c:choose>
                    <c:when test="${empty sessions}">
                        <tr><td colspan="7" class="text-center py-4 text-muted">No training sessions available.</td></tr>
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
                                <td class="text-end">
                                    <a href="${pageContext.request.contextPath}/attendance?action=record&sessionId=${s.sessionId}"
                                       class="btn btn-sm btn-primary">
                                        <i class="bi bi-clipboard-check me-1"></i> Record
                                    </a>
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
