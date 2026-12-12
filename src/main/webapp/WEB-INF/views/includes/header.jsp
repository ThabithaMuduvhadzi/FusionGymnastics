<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${not empty pageTitle ? pageTitle : 'Dashboard'} - TL Fusion Gymnastics</title>

    <!-- Google Fonts: Nunito -->
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Nunito:wght@400;600;700;800&display=swap" rel="stylesheet">

    <!-- Bootstrap 5.3.2 CSS -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">

    <!-- Bootstrap Icons 1.11.2 -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.2/font/bootstrap-icons.css" rel="stylesheet">

    <!-- Custom CSS -->
    <link href="${pageContext.request.contextPath}/assets/css/style.css" rel="stylesheet">
</head>
<body>

<c:set var="reqUri" value="${pageContext.request.requestURI}" />
<c:set var="user" value="${sessionScope.loggedInUser}" />

<div class="page-wrapper">
    <!-- Mobile Sidebar Overlay -->
    <div id="sidebarOverlay" class="sidebar-overlay"></div>

    <!-- Sidebar -->
    <nav id="sidebar" class="sidebar">
        <div class="sidebar-brand">
            <a href="${pageContext.request.contextPath}/dashboard" class="text-white text-decoration-none d-flex align-items-center gap-2">
                <img src="${pageContext.request.contextPath}/assets/img/logo.png" alt="Logo" class="sidebar-logo">
                <span class="fw-bold" style="font-size: 0.98rem;">TL Fusion Gymnastics</span>
            </a>
        </div>

        <ul class="sidebar-nav list-unstyled mt-2">
            <li>
                <a href="${pageContext.request.contextPath}/dashboard"
                   class="sidebar-link ${fn:contains(reqUri, '/dashboard') ? 'active' : ''}">
                    <i class="bi bi-speedometer2"></i>
                    <span>Dashboard</span>
                </a>
            </li>
            <li>
                <a href="${pageContext.request.contextPath}/gymnasts"
                   class="sidebar-link ${fn:contains(reqUri, '/gymnast') ? 'active' : ''}">
                    <i class="bi bi-people"></i>
                    <span>Gymnasts</span>
                </a>
            </li>
            <li>
                <a href="${pageContext.request.contextPath}/coaches"
                   class="sidebar-link ${fn:contains(reqUri, '/coach') ? 'active' : ''}">
                    <i class="bi bi-person-badge"></i>
                    <span>Coaches</span>
                </a>
            </li>
            <li>
                <a href="${pageContext.request.contextPath}/groups"
                   class="sidebar-link ${fn:contains(reqUri, '/group') ? 'active' : ''}">
                    <i class="bi bi-collection"></i>
                    <span>Training Groups</span>
                </a>
            </li>
            <li>
                <a href="${pageContext.request.contextPath}/schedules"
                   class="sidebar-link ${fn:contains(reqUri, '/schedule') ? 'active' : ''}">
                    <i class="bi bi-calendar3"></i>
                    <span>Schedules</span>
                </a>
            </li>
            <li>
                <a href="${pageContext.request.contextPath}/attendance"
                   class="sidebar-link ${fn:contains(reqUri, '/attendance') ? 'active' : ''}">
                    <i class="bi bi-clipboard-check"></i>
                    <span>Attendance</span>
                </a>
            </li>
            <c:if test="${user.role == 'ADMIN'}">
                <li>
                    <a href="${pageContext.request.contextPath}/memberships"
                       class="sidebar-link ${fn:contains(reqUri, '/membership') ? 'active' : ''}">
                        <i class="bi bi-card-checklist"></i>
                        <span>Memberships</span>
                    </a>
                </li>
                <li>
                    <a href="${pageContext.request.contextPath}/reports"
                       class="sidebar-link ${fn:contains(reqUri, '/report') ? 'active' : ''}">
                        <i class="bi bi-bar-chart-line"></i>
                        <span>Reports</span>
                    </a>
                </li>
                <li>
                    <a href="${pageContext.request.contextPath}/settings"
                       class="sidebar-link ${fn:contains(reqUri, '/settings') || fn:contains(reqUri, '/users') ? 'active' : ''}">
                        <i class="bi bi-gear"></i>
                        <span>Settings</span>
                    </a>
                </li>
            </c:if>
        </ul>

        <div class="sidebar-divider"></div>

        <div class="sidebar-user px-3 py-2">
            <div class="small text-white-50">Signed in as</div>
            <div class="fw-semibold text-white text-truncate">${user.fullName}</div>
            <span class="badge ${user.role == 'ADMIN' ? 'bg-primary' : 'bg-info'} mt-1">${user.role}</span>
        </div>

        <ul class="sidebar-nav list-unstyled mt-2">
            <li>
                <a href="${pageContext.request.contextPath}/logout" class="sidebar-link text-danger-subtle">
                    <i class="bi bi-box-arrow-right"></i>
                    <span>Logout</span>
                </a>
            </li>
        </ul>
    </nav>

    <!-- Content Wrapper -->
    <div class="content-wrapper">
        <!-- Top Navbar -->
        <header class="top-navbar">
            <div class="d-flex align-items-center gap-3">
                <button id="sidebarToggle" class="btn btn-outline-secondary btn-sm d-md-none" type="button" aria-label="Toggle navigation">
                    <i class="bi bi-list fs-5"></i>
                </button>
                <h5 class="mb-0 fw-bold text-dark">${not empty pageTitle ? pageTitle : 'Dashboard'}</h5>
            </div>

            <div class="dropdown">
                <button class="btn btn-light dropdown-toggle d-flex align-items-center gap-2 border" type="button"
                        id="userMenuDropdown" data-bs-toggle="dropdown" aria-expanded="false">
                    <i class="bi bi-person-circle fs-5 text-primary"></i>
                    <span class="d-none d-sm-inline fw-semibold">${user.fullName}</span>
                    <span class="badge ${user.role == 'ADMIN' ? 'bg-primary' : 'bg-info'}">${user.role}</span>
                </button>
                <ul class="dropdown-menu dropdown-menu-end shadow-sm" aria-labelledby="userMenuDropdown">
                    <li>
                        <a class="dropdown-item" href="${pageContext.request.contextPath}/change-password">
                            <i class="bi bi-key me-2"></i>Change Password
                        </a>
                    </li>
                    <c:if test="${user.role == 'ADMIN'}">
                        <li>
                            <a class="dropdown-item" href="${pageContext.request.contextPath}/settings">
                                <i class="bi bi-gear me-2"></i>System Settings
                            </a>
                        </li>
                    </c:if>
                    <li><hr class="dropdown-divider"></li>
                    <li>
                        <a class="dropdown-item text-danger" href="${pageContext.request.contextPath}/logout">
                            <i class="bi bi-box-arrow-right me-2"></i>Logout
                        </a>
                    </li>
                </ul>
            </div>
        </header>

        <!-- Main Content Area -->
        <main class="main-content">
            <c:if test="${not empty sessionScope.successMessage}">
                <div class="alert alert-success alert-dismissible fade show" role="alert">
                    <i class="bi bi-check-circle-fill me-2"></i>${sessionScope.successMessage}
                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                </div>
                <c:remove var="successMessage" scope="session"/>
            </c:if>
            <c:if test="${not empty sessionScope.errorMessage}">
                <div class="alert alert-danger alert-dismissible fade show" role="alert">
                    <i class="bi bi-exclamation-triangle-fill me-2"></i>${sessionScope.errorMessage}
                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                </div>
                <c:remove var="errorMessage" scope="session"/>
            </c:if>
            <c:if test="${not empty errorMessage}">
                <div class="alert alert-danger alert-dismissible fade show" role="alert">
                    <i class="bi bi-exclamation-triangle-fill me-2"></i>${errorMessage}
                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                </div>
            </c:if>
            <c:if test="${not empty warningMessage}">
                <div class="alert alert-warning alert-dismissible fade show" role="alert">
                    <i class="bi bi-exclamation-circle-fill me-2"></i>${warningMessage}
                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                </div>
            </c:if>
