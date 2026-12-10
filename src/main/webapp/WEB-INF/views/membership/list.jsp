<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Memberships" scope="request"/>
<jsp:include page="../includes/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2">
    <div>
        <h4 class="fw-bold mb-0">Membership Management</h4>
        <small class="text-muted">Track active, expiring, and expired memberships</small>
    </div>
    <a href="${pageContext.request.contextPath}/memberships?action=add" class="btn btn-primary">
        <i class="bi bi-plus-lg me-1"></i> Register Membership
    </a>
</div>

<div class="mb-3 d-flex gap-2 flex-wrap">
    <a href="${pageContext.request.contextPath}/memberships"
       class="btn btn-sm ${empty filterStatus ? 'btn-primary' : 'btn-outline-primary'}">All</a>
    <a href="${pageContext.request.contextPath}/memberships?status=Active"
       class="btn btn-sm ${filterStatus == 'Active' ? 'btn-success' : 'btn-outline-success'}">Active</a>
    <a href="${pageContext.request.contextPath}/memberships?action=expiring"
       class="btn btn-sm ${filterStatus == 'expiring' ? 'btn-warning' : 'btn-outline-warning'}">Expiring Soon (30 Days)</a>
    <a href="${pageContext.request.contextPath}/memberships?status=Expired"
       class="btn btn-sm ${filterStatus == 'Expired' ? 'btn-secondary' : 'btn-outline-secondary'}">Expired</a>
</div>

<div class="card">
    <div class="card-body p-0">
        <div class="table-responsive">
            <table class="table table-hover table-striped align-middle mb-0">
                <thead>
                <tr>
                    <th>Gymnast</th>
                    <th>Type</th>
                    <th>Start Date</th>
                    <th>End Date</th>
                    <th>Fee</th>
                    <th>Status</th>
                    <th class="text-end">Actions</th>
                </tr>
                </thead>
                <tbody>
                <c:choose>
                    <c:when test="${empty memberships}">
                        <tr><td colspan="7" class="text-center py-4 text-muted">No memberships found.</td></tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="m" items="${memberships}">
                            <tr>
                                <td class="fw-semibold">${m.gymnastName}</td>
                                <td>${m.membershipType}</td>
                                <td>${m.startDate}</td>
                                <td>${m.endDate}</td>
                                <td>R <fmt:formatNumber value="${m.fee}" minFractionDigits="2" maxFractionDigits="2"/></td>
                                <td>
                                    <span class="badge ${m.status == 'Active' ? 'bg-success' : (m.status == 'Expired' ? 'bg-secondary' : 'bg-danger')}">
                                        ${m.status}
                                    </span>
                                </td>
                                <td class="text-end">
                                    <a href="${pageContext.request.contextPath}/memberships?action=edit&id=${m.membershipId}"
                                       class="btn btn-sm btn-outline-primary" title="Edit">
                                        <i class="bi bi-pencil"></i>
                                    </a>
                                    <c:if test="${m.status == 'Active'}">
                                        <form action="${pageContext.request.contextPath}/memberships" method="post" class="d-inline"
                                              data-confirm="Mark this membership as Expired?">
                                            <input type="hidden" name="action" value="update-status">
                                            <input type="hidden" name="id" value="${m.membershipId}">
                                            <input type="hidden" name="status" value="Expired">
                                            <button type="submit" class="btn btn-sm btn-outline-warning" title="Mark Expired">
                                                <i class="bi bi-clock-history"></i>
                                            </button>
                                        </form>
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
