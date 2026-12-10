<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Record Attendance" scope="request"/>
<jsp:include page="../includes/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3">
    <div>
        <h4 class="fw-bold mb-0">Record Attendance: ${trainingSession.groupName}</h4>
        <small class="text-muted">${trainingSession.sessionDate} | ${trainingSession.startTime} - ${trainingSession.endTime} | ${trainingSession.location}</small>
    </div>
    <a href="${pageContext.request.contextPath}/attendance" class="btn btn-outline-secondary btn-sm">
        <i class="bi bi-arrow-left me-1"></i> Back
    </a>
</div>

<div class="card">
    <div class="card-body">
        <c:choose>
            <c:when test="${empty gymnasts}">
                <p class="text-muted mb-0">No gymnasts are assigned to this training group yet.</p>
            </c:when>
            <c:otherwise>
                <form action="${pageContext.request.contextPath}/attendance" method="post">
                    <input type="hidden" name="action" value="save">
                    <input type="hidden" name="sessionId" value="${trainingSession.sessionId}">

                    <div class="table-responsive">
                        <table class="table table-hover align-middle">
                            <thead>
                            <tr>
                                <th>Gymnast</th>
                                <th>Skill Level</th>
                                <th>Attendance Status</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="g" items="${gymnasts}">
                                <c:set var="prevStatus" value="${existingStatus[g.gymnastId]}" />
                                <tr>
                                    <td class="fw-semibold">
                                        ${g.fullName}
                                        <input type="hidden" name="gymnastId" value="${g.gymnastId}">
                                    </td>
                                    <td><span class="badge bg-info text-dark">${g.skillLevel}</span></td>
                                    <td>
                                        <div class="btn-group" role="group">
                                            <input type="radio" class="btn-check" name="status_${g.gymnastId}"
                                                   id="present_${g.gymnastId}" value="Present"
                                                   ${prevStatus == 'Present' || empty prevStatus ? 'checked' : ''}>
                                            <label class="btn btn-outline-success btn-sm" for="present_${g.gymnastId}">
                                                <i class="bi bi-check-lg"></i> Present
                                            </label>

                                            <input type="radio" class="btn-check" name="status_${g.gymnastId}"
                                                   id="absent_${g.gymnastId}" value="Absent"
                                                   ${prevStatus == 'Absent' ? 'checked' : ''}>
                                            <label class="btn btn-outline-danger btn-sm" for="absent_${g.gymnastId}">
                                                <i class="bi bi-x-lg"></i> Absent
                                            </label>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>

                    <div class="mt-3">
                        <button type="submit" class="btn btn-primary">
                            <i class="bi bi-save me-1"></i> Save Attendance
                        </button>
                    </div>
                </form>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<jsp:include page="../includes/footer.jsp"/>
