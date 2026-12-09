<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="${mode == 'edit' ? 'Edit Gymnast' : 'Add Gymnast'}" scope="request"/>
<jsp:include page="../includes/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h4 class="fw-bold mb-0">${mode == 'edit' ? 'Edit Gymnast' : 'Add New Gymnast'}</h4>
    <a href="${pageContext.request.contextPath}/gymnasts" class="btn btn-outline-secondary btn-sm">
        <i class="bi bi-arrow-left me-1"></i> Back to List
    </a>
</div>

<div class="card">
    <div class="card-body">
        <form action="${pageContext.request.contextPath}/gymnasts" method="post" class="needs-validation">
            <input type="hidden" name="action" value="${mode == 'edit' ? 'update' : 'save'}">
            <c:if test="${mode == 'edit'}">
                <input type="hidden" name="gymnastId" value="${gymnast.gymnastId}">
            </c:if>

            <div class="row g-3">
                <div class="col-md-6">
                    <label class="form-label">First Name <span class="text-danger">*</span></label>
                    <input type="text" name="firstName" class="form-control" required value="${gymnast.firstName}">
                </div>
                <div class="col-md-6">
                    <label class="form-label">Last Name <span class="text-danger">*</span></label>
                    <input type="text" name="lastName" class="form-control" required value="${gymnast.lastName}">
                </div>
                <div class="col-md-4">
                    <label class="form-label">Date of Birth</label>
                    <input type="date" name="dateOfBirth" class="form-control" value="${gymnast.dateOfBirth}">
                </div>
                <div class="col-md-4">
                    <label class="form-label">Gender</label>
                    <select name="gender" class="form-select">
                        <option value="Female" ${gymnast.gender == 'Female' ? 'selected' : ''}>Female</option>
                        <option value="Male" ${gymnast.gender == 'Male' ? 'selected' : ''}>Male</option>
                        <option value="Other" ${gymnast.gender == 'Other' ? 'selected' : ''}>Other</option>
                    </select>
                </div>
                <div class="col-md-4">
                    <label class="form-label">Skill Level</label>
                    <select name="skillLevel" class="form-select">
                        <option value="Beginner" ${gymnast.skillLevel == 'Beginner' ? 'selected' : ''}>Beginner</option>
                        <option value="Intermediate" ${gymnast.skillLevel == 'Intermediate' ? 'selected' : ''}>Intermediate</option>
                        <option value="Advanced" ${gymnast.skillLevel == 'Advanced' ? 'selected' : ''}>Advanced</option>
                        <option value="Elite" ${gymnast.skillLevel == 'Elite' ? 'selected' : ''}>Elite</option>
                    </select>
                </div>
                <div class="col-md-6">
                    <label class="form-label">Email</label>
                    <input type="email" name="email" class="form-control" value="${gymnast.email}">
                </div>
                <div class="col-md-6">
                    <label class="form-label">Phone</label>
                    <input type="text" name="phone" class="form-control" value="${gymnast.phone}">
                </div>
                <div class="col-12">
                    <label class="form-label">Address</label>
                    <input type="text" name="address" class="form-control" value="${gymnast.address}">
                </div>
                <div class="col-md-6">
                    <label class="form-label">Emergency Contact Name</label>
                    <input type="text" name="emergencyContactName" class="form-control" value="${gymnast.emergencyContactName}">
                </div>
                <div class="col-md-6">
                    <label class="form-label">Emergency Contact Phone</label>
                    <input type="text" name="emergencyContactPhone" class="form-control" value="${gymnast.emergencyContactPhone}">
                </div>
                <div class="col-md-6">
                    <label class="form-label">Enrollment Date</label>
                    <input type="date" name="enrollmentDate" class="form-control" value="${gymnast.enrollmentDate}">
                </div>
                <c:if test="${mode == 'edit'}">
                    <div class="col-md-6 d-flex align-items-end">
                        <div class="form-check form-switch">
                            <input class="form-check-input" type="checkbox" name="active" value="true" id="activeSwitch"
                                   ${gymnast.active ? 'checked' : ''}>
                            <label class="form-check-label" for="activeSwitch">Active Gymnast</label>
                        </div>
                    </div>
                </c:if>
                <div class="col-12">
                    <label class="form-label">Notes</label>
                    <textarea name="notes" class="form-control" rows="3">${gymnast.notes}</textarea>
                </div>
            </div>

            <div class="mt-4 d-flex gap-2">
                <button type="submit" class="btn btn-primary">
                    <i class="bi bi-check-lg me-1"></i> ${mode == 'edit' ? 'Update Gymnast' : 'Save Gymnast'}
                </button>
                <a href="${pageContext.request.contextPath}/gymnasts" class="btn btn-outline-secondary">Cancel</a>
            </div>
        </form>
    </div>
</div>

<jsp:include page="../includes/footer.jsp"/>
