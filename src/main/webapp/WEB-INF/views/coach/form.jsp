<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="${mode == 'edit' ? 'Edit Coach' : 'Add Coach'}" scope="request"/>
<jsp:include page="../includes/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h4 class="fw-bold mb-0">${mode == 'edit' ? 'Edit Coach' : 'Add New Coach'}</h4>
    <a href="${pageContext.request.contextPath}/coaches" class="btn btn-outline-secondary btn-sm">
        <i class="bi bi-arrow-left me-1"></i> Back to List
    </a>
</div>

<div class="card">
    <div class="card-body">
        <form action="${pageContext.request.contextPath}/coaches" method="post">
            <input type="hidden" name="action" value="${mode == 'edit' ? 'update' : 'save'}">
            <c:if test="${mode == 'edit'}">
                <input type="hidden" name="coachId" value="${coach.coachId}">
            </c:if>

            <div class="row g-3">
                <div class="col-md-6">
                    <label class="form-label">First Name <span class="text-danger">*</span></label>
                    <input type="text" name="firstName" class="form-control" required value="${coach.firstName}">
                </div>
                <div class="col-md-6">
                    <label class="form-label">Last Name <span class="text-danger">*</span></label>
                    <input type="text" name="lastName" class="form-control" required value="${coach.lastName}">
                </div>
                <div class="col-md-6">
                    <label class="form-label">Email</label>
                    <input type="email" name="email" class="form-control" value="${coach.email}">
                </div>
                <div class="col-md-6">
                    <label class="form-label">Phone</label>
                    <input type="text" name="phone" class="form-control" value="${coach.phone}">
                </div>
                <div class="col-md-6">
                    <label class="form-label">Specialization</label>
                    <input type="text" name="specialization" class="form-control" value="${coach.specialization}">
                </div>
                <div class="col-md-3">
                    <label class="form-label">Date of Birth</label>
                    <input type="date" name="dateOfBirth" class="form-control" value="${coach.dateOfBirth}">
                </div>
                <div class="col-md-3">
                    <label class="form-label">Hire Date</label>
                    <input type="date" name="hireDate" class="form-control" value="${coach.hireDate}">
                </div>
                <div class="col-md-6">
                    <label class="form-label">Link User Account</label>
                    <select name="userId" class="form-select">
                        <option value="">-- None --</option>
                        <c:forEach var="u" items="${availableUsers}">
                            <option value="${u.userId}" ${coach.userId == u.userId ? 'selected' : ''}>
                                ${u.fullName} (${u.username})
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <c:if test="${mode == 'edit'}">
                    <div class="col-md-6 d-flex align-items-end">
                        <div class="form-check form-switch">
                            <input class="form-check-input" type="checkbox" name="active" value="true" id="activeSwitch"
                                   ${coach.active ? 'checked' : ''}>
                            <label class="form-check-label" for="activeSwitch">Active Coach</label>
                        </div>
                    </div>
                </c:if>
            </div>

            <div class="mt-4 d-flex gap-2">
                <button type="submit" class="btn btn-primary">
                    <i class="bi bi-check-lg me-1"></i> ${mode == 'edit' ? 'Update Coach' : 'Save Coach'}
                </button>
                <a href="${pageContext.request.contextPath}/coaches" class="btn btn-outline-secondary">Cancel</a>
            </div>
        </form>
    </div>
</div>

<jsp:include page="../includes/footer.jsp"/>
