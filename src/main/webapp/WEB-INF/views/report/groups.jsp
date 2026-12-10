<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Training Group Report" scope="request"/>
<jsp:include page="../includes/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h4 class="fw-bold mb-0">Training Group Report</h4>
    <a href="${pageContext.request.contextPath}/reports" class="btn btn-outline-secondary btn-sm">Back</a>
</div>

<div class="card">
    <div class="card-body p-0">
        <table class="table table-striped table-hover mb-0">
            <thead><tr><th>Group Name</th><th>Skill Level</th><th>Enrolled</th><th>Max Capacity</th><th>Coaches</th><th>Status</th></tr></thead>
            <tbody>
            <c:forEach var="g" items="${groups}">
                <tr>
                    <td class="fw-semibold">${g.groupName}</td>
                    <td>${g.skillLevel}</td>
                    <td>${g.currentSize}</td>
                    <td>${g.maxCapacity}</td>
                    <td>${g.coachCount}</td>
                    <td><span class="badge ${g.active ? 'bg-success' : 'bg-secondary'}">${g.active ? 'Active' : 'Inactive'}</span></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="../includes/footer.jsp"/>
