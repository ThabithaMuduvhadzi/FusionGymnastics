<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Monthly Registrations" scope="request"/>
<jsp:include page="../includes/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2">
    <h4 class="fw-bold mb-0">Monthly Gymnast Registrations (${year})</h4>
    <div class="d-flex gap-2">
        <form action="${pageContext.request.contextPath}/reports" method="get" class="d-flex gap-2">
            <input type="hidden" name="action" value="monthly">
            <input type="number" name="year" class="form-control form-control-sm" value="${year}" min="2020" max="2030">
            <button type="submit" class="btn btn-primary btn-sm">View</button>
        </form>
        <a href="${pageContext.request.contextPath}/reports" class="btn btn-outline-secondary btn-sm">Back</a>
    </div>
</div>

<div class="card">
    <div class="card-body p-0">
        <table class="table table-striped mb-0">
            <thead><tr><th>Month</th><th>Registrations</th></tr></thead>
            <tbody>
            <c:choose>
                <c:when test="${empty monthlyData}">
                    <tr><td colspan="2" class="text-center text-muted py-4">No registrations recorded for ${year}.</td></tr>
                </c:when>
                <c:otherwise>
                    <c:forEach var="row" items="${monthlyData}">
                        <tr>
                            <td class="fw-semibold">Month ${row[0]}</td>
                            <td><span class="badge bg-primary">${row[1]}</span></td>
                        </tr>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="../includes/footer.jsp"/>
