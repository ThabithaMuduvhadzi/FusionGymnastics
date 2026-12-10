<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Activity Logs" scope="request"/>
<jsp:include page="../includes/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h4 class="fw-bold mb-0">System Activity Logs</h4>
    <a href="${pageContext.request.contextPath}/settings" class="btn btn-outline-secondary btn-sm">Back</a>
</div>

<div class="card">
    <div class="card-body p-0">
        <div class="table-responsive">
            <table class="table table-sm table-hover table-striped align-middle mb-0">
                <thead><tr><th>Time</th><th>User</th><th>Action</th><th>Details</th><th>IP</th></tr></thead>
                <tbody>
                <c:forEach var="log" items="${logs}">
                    <tr>
                        <td class="text-muted small">${log.createdAt}</td>
                        <td class="fw-semibold">${log.userName}</td>
                        <td><span class="badge bg-light text-dark border">${log.action}</span></td>
                        <td>${log.details}</td>
                        <td class="text-muted small">${log.ipAddress}</td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</div>

<jsp:include page="../includes/footer.jsp"/>
