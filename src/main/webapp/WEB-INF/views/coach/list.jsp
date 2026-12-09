<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Coaches" scope="request"/>
<jsp:include page="../includes/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2">
    <div>
        <h4 class="fw-bold mb-0">Coach Management</h4>
        <small class="text-muted">Manage coaching staff and group assignments</small>
    </div>
    <c:if test="${currentUser.role == 'ADMIN'}">
        <a href="${pageContext.request.contextPath}/coaches?action=add" class="btn btn-primary">
            <i class="bi bi-plus-lg me-1"></i> Add Coach
        </a>
    </c:if>
</div>

<div class="card mb-4">
    <div class="card-body">
        <form action="${pageContext.request.contextPath}/coaches" method="get" class="row g-2">
            <div class="col-md-8">
                <input type="text" name="search" class="form-control" placeholder="Search by name, email, or specialization..." value="${search}">
            </div>
            <div class="col-md-4 d-flex gap-2">
                <button type="submit" class="btn btn-primary"><i class="bi bi-search"></i> Search</button>
                <a href="${pageContext.request.contextPath}/coaches" class="btn btn-outline-secondary">Reset</a>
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
                    <th>Name</th>
                    <th>Specialization</th>
                    <th>Email</th>
                    <th>Phone</th>
                    <th>Hire Date</th>
                    <th>Status</th>
                    <th class="text-end">Actions</th>
                </tr>
                </thead>
                <tbody>
                <c:choose>
                    <c:when test="${empty coaches}">
                        <tr><td colspan="7" class="text-center py-4 text-muted">No coaches found.</td></tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="c" items="${coaches}">
                            <tr>
                                <td class="fw-semibold">${c.fullName}</td>
                                <td>${c.specialization}</td>
                                <td>${c.email}</td>
                                <td>${c.phone}</td>
                                <td>${c.hireDate}</td>
                                <td>
                                    <span class="badge ${c.active ? 'bg-success' : 'bg-secondary'}">
                                        ${c.active ? 'Active' : 'Inactive'}
                                    </span>
                                </td>
                                <td class="text-end">
                                    <a href="${pageContext.request.contextPath}/coaches?action=view&id=${c.coachId}"
                                       class="btn btn-sm btn-outline-info" title="View">
                                        <i class="bi bi-eye"></i>
                                    </a>
                                    <c:if test="${currentUser.role == 'ADMIN'}">
                                        <a href="${pageContext.request.contextPath}/coaches?action=edit&id=${c.coachId}"
                                           class="btn btn-sm btn-outline-primary" title="Edit">
                                            <i class="bi bi-pencil"></i>
                                        </a>
                                        <c:if test="${c.active}">
                                            <form action="${pageContext.request.contextPath}/coaches" method="post" class="d-inline"
                                                  data-confirm="Deactivate coach ${c.fullName}?">
                                                <input type="hidden" name="action" value="delete">
                                                <input type="hidden" name="id" value="${c.coachId}">
                                                <button type="submit" class="btn btn-sm btn-outline-danger" title="Deactivate">
                                                    <i class="bi bi-person-x"></i>
                                                </button>
                                            </form>
                                        </c:if>
                                    </c:if>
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

<jsp:include page="../includes/footer.jsp"/>
