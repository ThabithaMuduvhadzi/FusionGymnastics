<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="${mode == 'edit' ? 'Edit Membership' : 'Register Membership'}" scope="request"/>
<jsp:include page="../includes/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h4 class="fw-bold mb-0">${mode == 'edit' ? 'Edit Membership' : 'Register Membership'}</h4>
    <a href="${pageContext.request.contextPath}/memberships" class="btn btn-outline-secondary btn-sm">
        <i class="bi bi-arrow-left me-1"></i> Back
    </a>
</div>

<div class="card">
    <div class="card-body">
        <form action="${pageContext.request.contextPath}/memberships" method="post">
            <input type="hidden" name="action" value="${mode == 'edit' ? 'update' : 'save'}">
            <c:if test="${mode == 'edit'}">
                <input type="hidden" name="membershipId" value="${membership.membershipId}">
            </c:if>

            <div class="row g-3">
                <div class="col-md-6">
                    <label class="form-label">Gymnast <span class="text-danger">*</span></label>
                    <select name="gymnastId" class="form-select" required>
                        <option value="">-- Select Gymnast --</option>
                        <c:forEach var="g" items="${gymnasts}">
                            <option value="${g.gymnastId}" ${membership.gymnastId == g.gymnastId ? 'selected' : ''}>
                                ${g.fullName}
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-6">
                    <label class="form-label">Membership Type <span class="text-danger">*</span></label>
                    <select name="membershipType" class="form-select" required>
                        <option value="Monthly" ${membership.membershipType == 'Monthly' ? 'selected' : ''}>Monthly</option>
                        <option value="Quarterly" ${membership.membershipType == 'Quarterly' ? 'selected' : ''}>Quarterly</option>
                        <option value="Annual" ${membership.membershipType == 'Annual' ? 'selected' : ''}>Annual</option>
                    </select>
                </div>
                <div class="col-md-4">
                    <label class="form-label">Start Date <span class="text-danger">*</span></label>
                    <input type="date" name="startDate" class="form-control" required value="${membership.startDate}">
                </div>
                <div class="col-md-4">
                    <label class="form-label">End Date <span class="text-danger">*</span></label>
                    <input type="date" name="endDate" class="form-control" required value="${membership.endDate}">
                </div>
                <div class="col-md-4">
                    <label class="form-label">Fee (ZAR)</label>
                    <input type="number" step="0.01" min="0" name="fee" class="form-control"
                           value="${not empty membership.fee ? membership.fee : '350.00'}">
                </div>
                <c:if test="${mode == 'edit'}">
                    <div class="col-md-4">
                        <label class="form-label">Status</label>
                        <select name="status" class="form-select">
                            <option value="Active" ${membership.status == 'Active' ? 'selected' : ''}>Active</option>
                            <option value="Expired" ${membership.status == 'Expired' ? 'selected' : ''}>Expired</option>
                            <option value="Cancelled" ${membership.status == 'Cancelled' ? 'selected' : ''}>Cancelled</option>
                        </select>
                    </div>
                </c:if>
                <div class="col-12">
                    <label class="form-label">Notes</label>
                    <textarea name="notes" class="form-control" rows="2">${membership.notes}</textarea>
                </div>
            </div>

            <div class="mt-4 d-flex gap-2">
                <button type="submit" class="btn btn-primary">
                    <i class="bi bi-check-lg me-1"></i> ${mode == 'edit' ? 'Update Membership' : 'Save Membership'}
                </button>
                <a href="${pageContext.request.contextPath}/memberships" class="btn btn-outline-secondary">Cancel</a>
            </div>
        </form>
    </div>
</div>

<jsp:include page="../includes/footer.jsp"/>
