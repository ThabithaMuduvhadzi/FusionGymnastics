<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Coach Report" scope="request"/>
<jsp:include page="../includes/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2">
    <h4 class="fw-bold mb-0">Coach Report</h4>
    <div class="d-flex gap-2">
        <a href="${pageContext.request.contextPath}/reports?action=export-pdf&type=coaches" class="btn btn-danger btn-sm">
            <i class="bi bi-file-earmark-pdf me-1"></i> Export PDF
        </a>
        <a href="${pageContext.request.contextPath}/reports?action=export-csv&type=coaches" class="btn btn-success btn-sm">
            <i class="bi bi-file-earmark-spreadsheet me-1"></i> Export CSV
        </a>
        <a href="${pageContext.request.contextPath}/reports" class="btn btn-outline-secondary btn-sm">Back</a>
    </div>
</div>

<div class="card">
    <div class="card-body p-0">
        <table class="table table-striped table-hover mb-0">
            <thead><tr><th>Name</th><th>Specialization</th><th>Email</th><th>Assigned Groups</th><th>Status</th></tr></thead>
            <tbody>
            <c:forEach var="c" items="${coaches}">
                <tr>
                    <td class="fw-semibold">${c.fullName}</td>
                    <td>${c.specialization}</td>
                    <td>${c.email}</td>
                    <td>
                        <c:forEach var="grp" items="${coachGroups[c.coachId]}" varStatus="st">
                            ${grp.groupName}${!st.last ? ', ' : ''}
                        </c:forEach>
                    </td>
                    <td><span class="badge ${c.active ? 'bg-success' : 'bg-secondary'}">${c.active ? 'Active' : 'Inactive'}</span></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="../includes/footer.jsp"/>
