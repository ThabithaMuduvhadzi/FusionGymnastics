<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Attendance History" scope="request"/>
<jsp:include page="../includes/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2">
    <h4 class="fw-bold mb-0">Attendance History</h4>
    <a href="${pageContext.request.contextPath}/attendance" class="btn btn-outline-secondary btn-sm">
        <i class="bi bi-arrow-left me-1"></i> Back
    </a>
</div>

<div class="card mb-4">
    <div class="card-body">
        <form action="${pageContext.request.contextPath}/attendance" method="get" class="row g-2 align-items-end">
            <input type="hidden" name="action" value="history">
            <div class="col-md-6">
                <label class="form-label">Filter by Gymnast</label>
                <select name="gymnastId" class="form-select">
                    <option value="">All Gymnasts</option>
                    <c:forEach var="g" items="${gymnasts}">
                        <option value="${g.gymnastId}" ${param.gymnastId == g.gymnastId ? 'selected' : ''}>${g.fullName}</option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-3">
                <button type="submit" class="btn btn-primary">Filter</button>
                <a href="${pageContext.request.contextPath}/attendance?action=history" class="btn btn-outline-secondary">Reset</a>
            </div>
        </form>
    </div>
</div>

<div class="card">
    <div class="card-body p-0">
        <div class="table-responsive">
            <table class="table table-hover table-striped align-middle mb-0">
                <thead>
                <tr>
                    <th>Gymnast</th>
                    <th>Session</th>
                    <th>Status</th>
                    <th>Recorded At</th>
                </tr>
                </thead>
                <tbody>
                <c:choose>
                    <c:when test="${empty records}">
                        <tr><td colspan="4" class="text-center py-4 text-muted">No attendance records found.</td></tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="r" items="${records}">
                            <tr>
                                <td class="fw-semibold">${r.gymnastName}</td>
                                <td>${not empty r.sessionInfo ? r.sessionInfo : 'Session #'.concat(r.sessionId)}</td>
                                <td>
                                    <span class="badge ${r.status == 'Present' ? 'bg-success' : 'bg-danger'}">${r.status}</span>
                                </td>
                                <td>${r.recordedAt}</td>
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
