<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Centre Information" scope="request"/>
<jsp:include page="../includes/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h4 class="fw-bold mb-0">Centre Information</h4>
    <a href="${pageContext.request.contextPath}/settings" class="btn btn-outline-secondary btn-sm">Back</a>
</div>

<div class="card">
    <div class="card-body">
        <form action="${pageContext.request.contextPath}/settings" method="post">
            <input type="hidden" name="action" value="update-centre">

            <div class="row g-3">
                <div class="col-md-6">
                    <label class="form-label">Centre Name</label>
                    <input type="text" name="centre_name" class="form-control" required value="${settings['centre_name']}">
                </div>
                <div class="col-md-6">
                    <label class="form-label">Email</label>
                    <input type="email" name="centre_email" class="form-control" value="${settings['centre_email']}">
                </div>
                <div class="col-md-6">
                    <label class="form-label">Phone</label>
                    <input type="text" name="centre_phone" class="form-control" value="${settings['centre_phone']}">
                </div>
                <div class="col-md-6">
                    <label class="form-label">Website</label>
                    <input type="text" name="centre_website" class="form-control" value="${settings['centre_website']}">
                </div>
                <div class="col-12">
                    <label class="form-label">Address</label>
                    <input type="text" name="centre_address" class="form-control" value="${settings['centre_address']}">
                </div>
            </div>

            <div class="mt-4">
                <button type="submit" class="btn btn-primary">
                    <i class="bi bi-save me-1"></i> Save Settings
                </button>
            </div>
        </form>
    </div>
</div>

<jsp:include page="../includes/footer.jsp"/>
