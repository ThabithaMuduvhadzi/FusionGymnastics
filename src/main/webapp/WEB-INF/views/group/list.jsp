<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Training Groups" scope="request"/>
<jsp:include page="../includes/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2">
    <div>
        <h4 class="fw-bold mb-0">Training Groups</h4>
        <small class="text-muted">Manage training groups, capacities, and members</small>
    </div>
    <c:if test="${currentUser.role == 'ADMIN'}">
        <a href="${pageContext.request.contextPath}/groups?action=add" class="btn btn-primary">
            <i class="bi bi-plus-lg me-1"></i> Create Group
        </a>
    </c:if>
</div>

<div class="card">
    <div class="card-body p-0">
        <div class="table-responsive">
            <table class="table table-hover table-striped align-middle mb-0">
                <thead>
                <tr>
                    <th>Group Name</th>
                    <th>Skill Level</th>
                    <th>Capacity</th>
                    <th>Coaches</th>
                    <th>Status</th>
                    <th class="text-end">Actions</th>
                </tr>
                </thead>
                <tbody>
                <c:choose>
                    <c:when test="${empty groups}">
                        <tr><td colspan="6" class="text-center py-4 text-muted">No training groups found.</td></tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="g" items="${groups}">
                            <tr>
                                <td class="fw-semibold">${g.groupName}</td>
                                <td><span class="badge bg-info text-dark">${g.skillLevel}</span></td>
                                <td>${g.currentSize} / ${g.maxCapacity}</td>
                                <td>${g.coachCount}</td>
                                <td>
                                    <span class="badge ${g.active ? 'bg-success' : 'bg-secondary'}">
                                        ${g.active ? 'Active' : 'Inactive'}
                                    </span>
                                </td>
                                <td class="text-end">
                                    <a href="${pageContext.request.contextPath}/groups?action=view&id=${g.groupId}"
                                       class="btn btn-sm btn-outline-info" title="View Members">
                                        <i class="bi bi-people"></i>
                                    </a>
                                    <c:if test="${currentUser.role == 'ADMIN'}">
                                        <a href="${pageContext.request.contextPath}/groups?action=edit&id=${g.groupId}"
                                           class="btn btn-sm btn-outline-primary" title="Edit">
                                            <i class="bi bi-pencil"></i>
                                        </a>
                                        <c:if test="${g.active}">
                                            <form action="${pageContext.request.contextPath}/groups" method="post" class="d-inline"
                                                  data-confirm="Deactivate group ${g.groupName}?">
                                                <input type="hidden" name="action" value="delete">
                                                <input type="hidden" name="id" value="${g.groupId}">
                                                <button type="submit" class="btn btn-sm btn-outline-danger" title="Deactivate">
                                                    <i class="bi bi-x-circle"></i>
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
