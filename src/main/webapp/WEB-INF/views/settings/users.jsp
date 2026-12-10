<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="User Accounts" scope="request"/>
<jsp:include page="../includes/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2">
    <div>
        <h4 class="fw-bold mb-0">User Management</h4>
        <small class="text-muted">Manage system user accounts and roles</small>
    </div>
    <div class="d-flex gap-2">
        <a href="${pageContext.request.contextPath}/users?action=add" class="btn btn-primary btn-sm">
            <i class="bi bi-plus-lg me-1"></i> Add User
        </a>
        <a href="${pageContext.request.contextPath}/settings" class="btn btn-outline-secondary btn-sm">Back</a>
    </div>
</div>

<div class="card">
    <div class="card-body p-0">
        <table class="table table-hover table-striped align-middle mb-0">
            <thead>
            <tr>
                <th>Username</th>
                <th>Full Name</th>
                <th>Email</th>
                <th>Role</th>
                <th>Status</th>
                <th class="text-end">Actions</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="u" items="${users}">
                <tr>
                    <td class="fw-semibold">${u.username}</td>
                    <td>${u.fullName}</td>
                    <td>${u.email}</td>
                    <td><span class="badge ${u.role == 'ADMIN' ? 'bg-primary' : 'bg-info'}">${u.role}</span></td>
                    <td><span class="badge ${u.active ? 'bg-success' : 'bg-secondary'}">${u.active ? 'Active' : 'Inactive'}</span></td>
                    <td class="text-end">
                        <a href="${pageContext.request.contextPath}/users?action=edit&id=${u.userId}" class="btn btn-sm btn-outline-primary">
                            <i class="bi bi-pencil"></i>
                        </a>
                        <form action="${pageContext.request.contextPath}/users" method="post" class="d-inline">
                            <input type="hidden" name="action" value="toggle-status">
                            <input type="hidden" name="id" value="${u.userId}">
                            <button type="submit" class="btn btn-sm btn-outline-warning" title="Toggle Active Status">
                                <i class="bi bi-power"></i>
                            </button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="../includes/footer.jsp"/>
