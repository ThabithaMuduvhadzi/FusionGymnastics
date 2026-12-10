<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Dashboard" scope="request"/>
<jsp:include page="includes/header.jsp"/>

<c:choose>
    <c:when test="${currentUser.role == 'ADMIN'}">
        <!-- ADMIN STATISTIC CARDS -->
        <div class="row g-3 mb-4">
            <div class="col-xl-3 col-md-6">
                <div class="card stat-card card-primary h-100">
                    <div class="card-body d-flex justify-content-between align-items-center">
                        <div>
                            <div class="stat-label text-primary">Total Gymnasts</div>
                            <div class="stat-value">${totalGymnasts}</div>
                            <small class="text-muted">${activeGymnasts} active</small>
                        </div>
                        <i class="bi bi-people fs-1 text-primary opacity-25"></i>
                    </div>
                </div>
            </div>
            <div class="col-xl-3 col-md-6">
                <div class="card stat-card card-success h-100">
                    <div class="card-body d-flex justify-content-between align-items-center">
                        <div>
                            <div class="stat-label text-success">Total Coaches</div>
                            <div class="stat-value">${totalCoaches}</div>
                            <small class="text-muted">${activeGroups} active groups</small>
                        </div>
                        <i class="bi bi-person-badge fs-1 text-success opacity-25"></i>
                    </div>
                </div>
            </div>
            <div class="col-xl-3 col-md-6">
                <div class="card stat-card card-info h-100">
                    <div class="card-body d-flex justify-content-between align-items-center">
                        <div>
                            <div class="stat-label text-info">Upcoming Sessions</div>
                            <div class="stat-value">${upcomingSessionCount}</div>
                            <small class="text-muted">Attendance: <fmt:formatNumber value="${attendanceRate}" maxFractionDigits="1"/>%</small>
                        </div>
                        <i class="bi bi-calendar3 fs-1 text-info opacity-25"></i>
                    </div>
                </div>
            </div>
            <div class="col-xl-3 col-md-6">
                <div class="card stat-card card-warning h-100">
                    <div class="card-body d-flex justify-content-between align-items-center">
                        <div>
                            <div class="stat-label text-warning">Expiring Memberships</div>
                            <div class="stat-value">${expiringMembershipCount}</div>
                            <small class="text-muted">${activeMemberships} active total</small>
                        </div>
                        <i class="bi bi-exclamation-triangle fs-1 text-warning opacity-25"></i>
                    </div>
                </div>
            </div>
        </div>

        <div class="row g-4">
            <!-- Upcoming Sessions -->
            <div class="col-lg-6">
                <div class="card h-100">
                    <div class="card-header d-flex justify-content-between align-items-center">
                        <span>Upcoming Training Sessions</span>
                        <a href="${pageContext.request.contextPath}/schedules" class="btn btn-sm btn-outline-primary">View All</a>
                    </div>
                    <div class="card-body p-0">
                        <table class="table table-hover mb-0">
                            <thead><tr><th>Date</th><th>Time</th><th>Group</th><th>Location</th></tr></thead>
                            <tbody>
                            <c:choose>
                                <c:when test="${empty upcomingSessions}">
                                    <tr><td colspan="4" class="text-center text-muted py-3">No upcoming sessions.</td></tr>
                                </c:when>
                                <c:otherwise>
                                    <c:forEach var="s" items="${upcomingSessions}">
                                        <tr>
                                            <td>${s.sessionDate}</td>
                                            <td>${s.startTime}</td>
                                            <td class="fw-semibold">${s.groupName}</td>
                                            <td>${s.location}</td>
                                        </tr>
                                    </c:forEach>
                                </c:otherwise>
                            </c:choose>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>

            <!-- Expiring Memberships -->
            <div class="col-lg-6">
                <div class="card h-100">
                    <div class="card-header d-flex justify-content-between align-items-center">
                        <span>Memberships Expiring Soon (30 Days)</span>
                        <a href="${pageContext.request.contextPath}/memberships?action=expiring" class="btn btn-sm btn-outline-warning">View All</a>
                    </div>
                    <div class="card-body p-0">
                        <table class="table table-hover mb-0">
                            <thead><tr><th>Gymnast</th><th>Type</th><th>End Date</th></tr></thead>
                            <tbody>
                            <c:choose>
                                <c:when test="${empty expiringMemberships}">
                                    <tr><td colspan="3" class="text-center text-muted py-3">No memberships expiring soon.</td></tr>
                                </c:when>
                                <c:otherwise>
                                    <c:forEach var="m" items="${expiringMemberships}">
                                        <tr>
                                            <td class="fw-semibold">${m.gymnastName}</td>
                                            <td>${m.membershipType}</td>
                                            <td><span class="badge bg-warning text-dark">${m.endDate}</span></td>
                                        </tr>
                                    </c:forEach>
                                </c:otherwise>
                            </c:choose>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>

            <!-- Recent Activities -->
            <div class="col-12">
                <div class="card">
                    <div class="card-header d-flex justify-content-between align-items-center">
                        <span>Recent Activity</span>
                        <a href="${pageContext.request.contextPath}/settings?action=logs" class="btn btn-sm btn-outline-secondary">Full Log</a>
                    </div>
                    <div class="card-body p-0">
                        <table class="table table-sm table-hover mb-0">
                            <thead><tr><th>User</th><th>Action</th><th>Details</th><th>Time</th></tr></thead>
                            <tbody>
                            <c:forEach var="log" items="${recentLogs}">
                                <tr>
                                    <td class="fw-semibold">${log.userName}</td>
                                    <td><span class="badge bg-light text-dark border">${log.action}</span></td>
                                    <td>${log.details}</td>
                                    <td class="text-muted small">${log.createdAt}</td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>
    </c:when>

    <c:otherwise>
        <!-- COACH DASHBOARD -->
        <div class="row g-3 mb-4">
            <div class="col-md-4">
                <div class="card stat-card card-primary h-100">
                    <div class="card-body">
                        <div class="stat-label text-primary">Assigned Groups</div>
                        <div class="stat-value">${assignedGroupCount != null ? assignedGroupCount : 0}</div>
                    </div>
                </div>
            </div>
            <div class="col-md-4">
                <div class="card stat-card card-success h-100">
                    <div class="card-body">
                        <div class="stat-label text-success">My Gymnasts</div>
                        <div class="stat-value">${totalGymnastsInGroups != null ? totalGymnastsInGroups : 0}</div>
                    </div>
                </div>
            </div>
            <div class="col-md-4">
                <div class="card stat-card card-info h-100">
                    <div class="card-body">
                        <div class="stat-label text-info">Upcoming Sessions</div>
                        <div class="stat-value">${upcomingSessionCount != null ? upcomingSessionCount : 0}</div>
                    </div>
                </div>
            </div>
        </div>

        <div class="row g-4">
            <div class="col-md-6">
                <div class="card h-100">
                    <div class="card-header">My Assigned Training Groups</div>
                    <div class="card-body">
                        <c:choose>
                            <c:when test="${empty assignedGroups}">
                                <p class="text-muted mb-0">No training groups assigned.</p>
                            </c:when>
                            <c:otherwise>
                                <ul class="list-group list-group-flush">
                                    <c:forEach var="g" items="${assignedGroups}">
                                        <li class="list-group-item d-flex justify-content-between align-items-center px-0">
                                            <a href="${pageContext.request.contextPath}/groups?action=view&id=${g.groupId}" class="fw-semibold text-decoration-none">
                                                ${g.groupName}
                                            </a>
                                            <span class="badge bg-info text-dark">${g.currentSize} / ${g.maxCapacity}</span>
                                        </li>
                                    </c:forEach>
                                </ul>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>

            <div class="col-md-6">
                <div class="card h-100">
                    <div class="card-header">My Upcoming Sessions</div>
                    <div class="card-body p-0">
                        <table class="table table-hover mb-0">
                            <thead><tr><th>Date</th><th>Time</th><th>Group</th><th>Action</th></tr></thead>
                            <tbody>
                            <c:choose>
                                <c:when test="${empty upcomingSessions}">
                                    <tr><td colspan="4" class="text-center text-muted py-3">No upcoming sessions.</td></tr>
                                </c:when>
                                <c:otherwise>
                                    <c:forEach var="s" items="${upcomingSessions}">
                                        <tr>
                                            <td>${s.sessionDate}</td>
                                            <td>${s.startTime}</td>
                                            <td>${s.groupName}</td>
                                            <td>
                                                <a href="${pageContext.request.contextPath}/attendance?action=record&sessionId=${s.sessionId}"
                                                   class="btn btn-sm btn-outline-success">Attendance</a>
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
    </c:otherwise>
</c:choose>

<jsp:include page="includes/footer.jsp"/>
