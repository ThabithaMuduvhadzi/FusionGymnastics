<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Attendance Summary" scope="request"/>
<jsp:include page="../includes/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h4 class="fw-bold mb-0">Attendance Summary</h4>
    <a href="${pageContext.request.contextPath}/attendance" class="btn btn-outline-secondary btn-sm">
        <i class="bi bi-arrow-left me-1"></i> Back
    </a>
</div>

<div class="row g-4 mb-4">
    <div class="col-md-6">
        <div class="card stat-card card-success">
            <div class="card-body">
                <div class="stat-label text-success">Overall Attendance Rate</div>
                <div class="stat-value"><fmt:formatNumber value="${overallRate}" maxFractionDigits="1"/>%</div>
            </div>
        </div>
    </div>
    <div class="col-md-6">
        <div class="card stat-card card-primary">
            <div class="card-body">
                <div class="stat-label text-primary">Present Today</div>
                <div class="stat-value">${presentToday}</div>
            </div>
        </div>
    </div>
</div>

<div class="card">
    <div class="card-header">Attendance Rate by Training Group</div>
    <div class="card-body p-0">
        <table class="table table-hover mb-0">
            <thead>
            <tr>
                <th>Training Group</th>
                <th>Skill Level</th>
                <th>Attendance Rate</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="g" items="${groups}">
                <tr>
                    <td class="fw-semibold">${g.groupName}</td>
                    <td>${g.skillLevel}</td>
                    <td>
                        <c:set var="rate" value="${groupRates[g.groupId]}" />
                        <div class="d-flex align-items-center gap-2">
                            <div class="progress flex-grow-1" style="height: 10px;">
                                <div class="progress-bar bg-success" style="width: ${rate}%"></div>
                            </div>
                            <span class="fw-semibold"><fmt:formatNumber value="${rate}" maxFractionDigits="1"/>%</span>
                        </div>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="../includes/footer.jsp"/>
