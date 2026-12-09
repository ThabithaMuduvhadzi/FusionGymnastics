<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Sign In - Stellar Gymnastics Centre</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Nunito:wght@300;400;600;700;800&display=swap" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.2/font/bootstrap-icons.min.css" rel="stylesheet">
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body {
            font-family: 'Nunito', sans-serif;
            min-height: 100vh;
            display: flex;
            background: #f3f8fa;
        }
        .login-wrapper {
            display: flex;
            width: 100%;
            min-height: 100vh;
        }
        .login-brand {
            flex: 1;
            background: linear-gradient(145deg, #066279 0%, #033542 100%);
            display: flex;
            flex-direction: column;
            justify-content: center;
            align-items: center;
            padding: 3rem;
            color: #fff;
            text-align: center;
        }
        .brand-logo {
            width: 112px;
            height: 112px;
            object-fit: contain;
            margin-bottom: 1.25rem;
            border-radius: 20px;
            background: #066279;
            padding: 6px;
            box-shadow: 0 10px 30px rgba(0, 0, 0, 0.25);
        }
        .brand-content h1 {
            font-size: 2.25rem;
            font-weight: 800;
            margin-bottom: 0.65rem;
        }
        .brand-content p {
            font-size: 1.05rem;
            opacity: 0.88;
            max-width: 360px;
            margin: 0 auto;
        }
        .brand-features {
            margin-top: 2.25rem;
            text-align: left;
            display: inline-block;
        }
        .brand-features .feature-item {
            display: flex;
            align-items: center;
            margin-bottom: 0.85rem;
            font-size: 0.95rem;
        }
        .brand-features .feature-item i {
            font-size: 1.15rem;
            margin-right: 0.75rem;
            color: #f77f00;
        }
        .login-form-panel {
            flex: 1;
            display: flex;
            justify-content: center;
            align-items: center;
            padding: 2rem;
        }
        .login-card {
            width: 100%;
            max-width: 430px;
            background: #fff;
            border-radius: 1rem;
            box-shadow: 0 0.5rem 2rem rgba(6, 98, 121, 0.12);
            padding: 2.75rem;
            border-top: 4px solid #066279;
        }
        .login-card h2 {
            font-weight: 800;
            color: #044657;
            margin-bottom: 0.25rem;
        }
        .btn-login {
            background: linear-gradient(135deg, #066279, #044657);
            border: none;
            border-radius: 0.5rem;
            padding: 0.8rem 1.5rem;
            font-weight: 700;
            width: 100%;
            color: #fff;
        }
        .btn-login:hover {
            background: linear-gradient(135deg, #044657, #033542);
            color: #fff;
        }
        .form-control:focus {
            border-color: #066279;
            box-shadow: 0 0 0 0.2rem rgba(6, 98, 121, 0.18);
        }
        @media (max-width: 991.98px) {
            .login-wrapper { flex-direction: column; }
            .brand-features { display: none; }
        }
    </style>
</head>
<body>
    <div class="login-wrapper">
        <div class="login-brand">
            <div class="brand-content">
                <img src="${pageContext.request.contextPath}/assets/img/logo.png" alt="Stellar Gymnastics Centre Logo" class="brand-logo">
                <h1>Stellar Gymnastics Centre</h1>
                <p>Empowering athletes to reach for the stars, one routine at a time.</p>
                <div class="brand-features">
                    <div class="feature-item"><i class="bi bi-check-circle-fill"></i><span>Manage gymnasts &amp; coaches</span></div>
                    <div class="feature-item"><i class="bi bi-check-circle-fill"></i><span>Schedule training sessions</span></div>
                    <div class="feature-item"><i class="bi bi-check-circle-fill"></i><span>Track attendance &amp; memberships</span></div>
                    <div class="feature-item"><i class="bi bi-check-circle-fill"></i><span>Generate reports &amp; analytics</span></div>
                </div>
            </div>
        </div>

        <div class="login-form-panel">
            <div class="login-card">
                <h2>Welcome Back</h2>
                <p class="text-muted mb-4">Sign in to your account to continue</p>

                <c:if test="${not empty error}">
                    <div class="alert alert-danger alert-dismissible fade show">${error}</div>
                </c:if>
                <c:if test="${not empty message}">
                    <div class="alert alert-success alert-dismissible fade show">${message}</div>
                </c:if>
                <c:if test="${param.message == 'loggedout' || param.message == 'logged_out'}">
                    <div class="alert alert-success alert-dismissible fade show">You have been logged out successfully.</div>
                </c:if>

                <form action="${pageContext.request.contextPath}/login" method="POST">
                    <div class="mb-3">
                        <label for="username" class="form-label">Username</label>
                        <div class="input-group">
                            <span class="input-group-text"><i class="bi bi-person-fill text-primary"></i></span>
                            <input type="text" class="form-control" id="username" name="username"
                                   placeholder="Enter your username" value="${username}" required autofocus>
                        </div>
                    </div>

                    <div class="mb-4">
                        <label for="password" class="form-label">Password</label>
                        <div class="input-group">
                            <span class="input-group-text"><i class="bi bi-lock-fill text-primary"></i></span>
                            <input type="password" class="form-control" id="password" name="password"
                                   placeholder="Enter your password" required>
                            <button class="btn btn-outline-secondary toggle-password" type="button" data-target="password">
                                <i class="bi bi-eye"></i>
                            </button>
                        </div>
                    </div>

                    <button type="submit" class="btn btn-login">
                        <i class="bi bi-box-arrow-in-right me-2"></i>Sign In
                    </button>
                </form>

                <div class="text-center mt-4">
                    <small class="text-muted">&copy; 2026 Stellar Gymnastics Centre</small>
                </div>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
    <script src="${pageContext.request.contextPath}/assets/js/script.js"></script>
</body>
</html>
