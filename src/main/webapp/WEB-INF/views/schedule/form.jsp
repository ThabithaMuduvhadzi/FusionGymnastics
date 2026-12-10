<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="${mode == 'edit' ? 'Edit Training Session' : 'Schedule Training Session'}" scope="request"/>
<jsp:include page="../includes/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h4 class="fw-bold mb-0">${mode == 'edit' ? 'Edit Training Session' : 'Schedule New Session'}</h4>
    <a href="${pageContext.request.contextPath}/schedules" class="btn btn-outline-secondary btn-sm">
        <i class="bi bi-arrow-left me-1"></i> Back to Schedules
    </a>
</div>

<div class="card">
    <div class="card-body">
        <form action="${pageContext.request.contextPath}/schedules" method="post">
            <input type="hidden" name="action" value="${mode == 'edit' ? 'update' : 'save'}">
            <c:if test="${mode == 'edit'}">
                <input type="hidden" name="sessionId" value="${trainingSession.sessionId}">
            </c:if>

            <div class="row g-3">
                <div class="col-md-6">
                    <label class="form-label">Training Group <span class="text-danger">*</span></label>
                    <select name="groupId" class="form-select" required>
                        <option value="">-- Select Group --</option>
                        <c:forEach var="g" items="${groups}">
                            <option value="${g.groupId}" ${trainingSession.groupId == g.groupId ? 'selected' : ''}>
                                ${g.groupName} (${g.skillLevel})
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-6">
                    <label class="form-label">Coach</label>
                    <select name="coachId" class="form-select">
                        <option value="">-- Unassigned --</option>
                        <c:forEach var="c" items="${coaches}">
                            <option value="${c.coachId}" ${trainingSession.coachId == c.coachId ? 'selected' : ''}>
                                ${c.fullName} (${c.specialization})
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-4">
                    <label class="form-label">Session Date <span class="text-danger">*</span></label>
                    <input type="date" name="sessionDate" class="form-control" required value="${trainingSession.sessionDate}">
                </div>
                <div class="col-md-4">
                    <label class="form-label">Start Time <span class="text-danger">*</span></label>
                    <input type="time" name="startTime" class="form-control" required value="${trainingSession.startTime}">
                </div>
                <div class="col-md-4">
                    <label class="form-label">End Time <span class="text-danger">*</span></label>
                    <input type="time" name="endTime" class="form-control" required value="${trainingSession.endTime}">
                </div>
                <div class="col-md-6">
                    <label class="form-label">Location <span class="text-danger">*</span></label>
                    <input type="text" name="location" class="form-control" required placeholder="e.g. Main Hall"
                           value="${trainingSession.location}">
                </div>
                <c:if test="${mode == 'edit'}">
                    <div class="col-md-6">
                        <label class="form-label">Status</label>
                        <select name="status" class="form-select">
                            <option value="Scheduled" ${trainingSession.status == 'Scheduled' ? 'selected' : ''}>Scheduled</option>
                            <option value="Completed" ${trainingSession.status == 'Completed' ? 'selected' : ''}>Completed</option>
                            <option value="Cancelled" ${trainingSession.status == 'Cancelled' ? 'selected' : ''}>Cancelled</option>
                        </select>
                    </div>
                </c:if>
                <div class="col-12">
                    <label class="form-label">Notes</label>
                    <textarea name="notes" class="form-control" rows="2">${trainingSession.notes}</textarea>
                </div>
            </div>

            <div class="mt-4 d-flex gap-2">
                <button type="submit" class="btn btn-primary">
                    <i class="bi bi-check-lg me-1"></i> ${mode == 'edit' ? 'Update Session' : 'Create Session'}
                </button>
                <a href="${pageContext.request.contextPath}/schedules" class="btn btn-outline-secondary">Cancel</a>
            </div>
        </form>
    </div>
</div>

<jsp:include page="../includes/footer.jsp"/>
