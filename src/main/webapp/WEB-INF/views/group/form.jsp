<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="${mode == 'edit' ? 'Edit Training Group' : 'Create Training Group'}" scope="request"/>
<jsp:include page="../includes/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h4 class="fw-bold mb-0">${mode == 'edit' ? 'Edit Training Group' : 'Create Training Group'}</h4>
    <a href="${pageContext.request.contextPath}/groups" class="btn btn-outline-secondary btn-sm">
        <i class="bi bi-arrow-left me-1"></i> Back to List
    </a>
</div>

<div class="card">
    <div class="card-body">
        <form action="${pageContext.request.contextPath}/groups" method="post">
            <input type="hidden" name="action" value="${mode == 'edit' ? 'update' : 'save'}">
            <c:if test="${mode == 'edit'}">
                <input type="hidden" name="groupId" value="${group.groupId}">
            </c:if>

            <div class="row g-3">
                <div class="col-md-6">
                    <label class="form-label">Group Name <span class="text-danger">*</span></label>
                    <input type="text" name="groupName" class="form-control" required value="${group.groupName}">
                </div>
                <div class="col-md-3">
                    <label class="form-label">Skill Level</label>
                    <select name="skillLevel" class="form-select">
                        <option value="Beginner" ${group.skillLevel == 'Beginner' ? 'selected' : ''}>Beginner</option>
                        <option value="Intermediate" ${group.skillLevel == 'Intermediate' ? 'selected' : ''}>Intermediate</option>
                        <option value="Advanced" ${group.skillLevel == 'Advanced' ? 'selected' : ''}>Advanced</option>
                        <option value="Elite" ${group.skillLevel == 'Elite' ? 'selected' : ''}>Elite</option>
                    </select>
                </div>
                <div class="col-md-3">
                    <label class="form-label">Max Capacity <span class="text-danger">*</span></label>
                    <input type="number" name="maxCapacity" class="form-control" min="1" required
                           value="${not empty group.maxCapacity ? group.maxCapacity : 15}">
                </div>
                <div class="col-12">
                    <label class="form-label">Description</label>
                    <textarea name="description" class="form-control" rows="3">${group.description}</textarea>
                </div>
                <c:if test="${mode == 'edit'}">
                    <div class="col-12">
                        <div class="form-check form-switch">
                            <input class="form-check-input" type="checkbox" name="active" value="true" id="activeSwitch"
                                   ${group.active ? 'checked' : ''}>
                            <label class="form-check-label" for="activeSwitch">Active Group</label>
                        </div>
                    </div>
                </c:if>
            </div>

            <div class="mt-4 d-flex gap-2">
                <button type="submit" class="btn btn-primary">
                    <i class="bi bi-check-lg me-1"></i> ${mode == 'edit' ? 'Update Group' : 'Save Group'}
                </button>
                <a href="${pageContext.request.contextPath}/groups" class="btn btn-outline-secondary">Cancel</a>
            </div>
        </form>
    </div>
</div>

<jsp:include page="../includes/footer.jsp"/>
