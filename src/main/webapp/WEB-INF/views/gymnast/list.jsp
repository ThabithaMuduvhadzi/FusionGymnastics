<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Gymnasts" scope="request"/>
<jsp:include page="../includes/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2">
    <div>
        <h4 class="fw-bold mb-0">Gymnast Management</h4>
        <small class="text-muted">Manage enrolled gymnasts and their profiles</small>
    </div>
    <c:if test="${currentUser.role == 'ADMIN'}">
        <a href="${pageContext.request.contextPath}/gymnasts?action=add" class="btn btn-primary">
            <i class="bi bi-plus-lg me-1"></i> Add Gymnast
        </a>
    </c:if>
</div>

<!-- Search & Filter -->
<div class="card mb-4">
    <div class="card-body">
        <form action="${pageContext.request.contextPath}/gymnasts" method="get" class="row g-2 align-items-end">
            <div class="col-md-4">
                <label class="form-label">Search</label>
                <input type="text" name="search" class="form-control" placeholder="Name, email, or skill level..." value="${search}">
            </div>
            <div class="col-md-3">
                <label class="form-label">Skill Level</label>
                <select name="skillLevel" class="form-select">
                    <option value="">All Levels</option>
                    <option value="Beginner" ${skillLevel == 'Beginner' ? 'selected' : ''}>Beginner</option>
                    <option value="Intermediate" ${skillLevel == 'Intermediate' ? 'selected' : ''}>Intermediate</option>
                    <option value="Advanced" ${skillLevel == 'Advanced' ? 'selected' : ''}>Advanced</option>
                    <option value="Elite" ${skillLevel == 'Elite' ? 'selected' : ''}>Elite</option>
                </select>
            </div>
            <div class="col-md-3">
                <label class="form-label">Status</label>
                <select name="status" class="form-select">
                    <option value="">All</option>
                    <option value="active" ${status == 'active' ? 'selected' : ''}>Active</option>
                    <option value="inactive" ${status == 'inactive' ? 'selected' : ''}>Inactive</option>
                </select>
            </div>
            <div class="col-md-2 d-flex gap-1">
                <button type="submit" class="btn btn-primary w-100"><i class="bi bi-search"></i> Filter</button>
                <a href="${pageContext.request.contextPath}/gymnasts" class="btn btn-outline-secondary">Reset</a>
            </div>
        </form>
    </div>
</div>

<!-- Gymnasts Table -->
<div class="card">
    <div class="card-body p-0">
        <div class="table-responsive">
            <table class="table table-hover table-striped align-middle mb-0">
                <thead>
                <tr>
                    <th>Name</th>
                    <th>Gender</th>
                    <th>Skill Level</th>
                    <th>Phone</th>
                    <th>Enrolled</th>
                    <th>Status</th>
                    <th class="text-end">Actions</th>
                </tr>
                </thead>
                <tbody>
                <c:choose>
                    <c:when test="${empty gymnasts}">
                        <tr><td colspan="7" class="text-center py-4 text-muted">No gymnasts found.</td></tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="g" items="${gymnasts}">
                            <tr>
                                <td class="fw-semibold">${g.fullName}</td>
                                <td>${g.gender}</td>
                                <td><span class="badge bg-info text-dark">${g.skillLevel}</span></td>
                                <td>${g.phone}</td>
                                <td>${g.enrollmentDate}</td>
                                <td>
                                    <span class="badge ${g.active ? 'bg-success' : 'bg-secondary'}">
                                        ${g.active ? 'Active' : 'Inactive'}
                                    </span>
                                </td>
                                <td class="text-end">
                                    <a href="${pageContext.request.contextPath}/gymnasts?action=view&id=${g.gymnastId}"
                                       class="btn btn-sm btn-outline-info" title="View Profile">
                                        <i class="bi bi-eye"></i>
                                    </a>
                                    <c:if test="${currentUser.role == 'ADMIN'}">
                                        <a href="${pageContext.request.contextPath}/gymnasts?action=edit&id=${g.gymnastId}"
                                           class="btn btn-sm btn-outline-primary" title="Edit">
                                            <i class="bi bi-pencil"></i>
                                        </a>
                                        <c:if test="${g.active}">
                                            <form action="${pageContext.request.contextPath}/gymnasts" method="post" class="d-inline"
                                                  data-confirm="Deactivate gymnast ${g.fullName}?">
                                                <input type="hidden" name="action" value="delete">
                                                <input type="hidden" name="id" value="${g.gymnastId}">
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
