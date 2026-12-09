<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Change Password" />
<%@ include file="/WEB-INF/views/includes/header.jsp" %>

<!-- Page Header -->
<div class="page-header">
    <div class="row align-items-center">
        <div class="col">
            <h1 class="page-title">Change Password</h1>
            <nav aria-label="breadcrumb">
                <ol class="breadcrumb">
                    <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/dashboard">Dashboard</a></li>
                    <li class="breadcrumb-item active" aria-current="page">Change Password</li>
                </ol>
            </nav>
        </div>
    </div>
</div>

<div class="row justify-content-center">
    <div class="col-lg-6 col-md-8">
        <div class="card shadow-sm">
            <div class="card-header bg-white py-3">
                <h5 class="card-title mb-0">
                    <i class="bi bi-shield-lock me-2"></i>Update Your Password
                </h5>
            </div>
            <div class="card-body p-4">

                <!-- Success Message -->
                <c:if test="${not empty success}">
                    <div class="alert alert-success alert-dismissible fade show d-flex align-items-center" role="alert">
                        <i class="bi bi-check-circle-fill me-2"></i>
                        <div>${success}</div>
                        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                    </div>
                </c:if>

                <!-- Error Message -->
                <c:if test="${not empty error}">
                    <div class="alert alert-danger alert-dismissible fade show d-flex align-items-center" role="alert">
                        <i class="bi bi-exclamation-triangle-fill me-2"></i>
                        <div>${error}</div>
                        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                    </div>
                </c:if>

                <form action="${pageContext.request.contextPath}/change-password" method="POST" id="changePasswordForm" novalidate>
                    <!-- Current Password -->
                    <div class="mb-3">
                        <label for="currentPassword" class="form-label">
                            <i class="bi bi-lock me-1"></i>Current Password <span class="text-danger">*</span>
                        </label>
                        <div class="input-group">
                            <input type="password" class="form-control" id="currentPassword"
                                   name="currentPassword" required placeholder="Enter current password">
                            <button class="btn btn-outline-secondary toggle-password" type="button"
                                    data-target="currentPassword" tabindex="-1">
                                <i class="bi bi-eye"></i>
                            </button>
                        </div>
                    </div>

                    <hr class="my-4">

                    <!-- New Password -->
                    <div class="mb-3">
                        <label for="newPassword" class="form-label">
                            <i class="bi bi-key me-1"></i>New Password <span class="text-danger">*</span>
                        </label>
                        <div class="input-group">
                            <input type="password" class="form-control" id="newPassword"
                                   name="newPassword" required minlength="6"
                                   placeholder="Enter new password (min. 6 characters)">
                            <button class="btn btn-outline-secondary toggle-password" type="button"
                                    data-target="newPassword" tabindex="-1">
                                <i class="bi bi-eye"></i>
                            </button>
                        </div>
                        <div class="form-text">Password must be at least 6 characters long.</div>
                        <div id="passwordStrength" class="mt-2" style="display: none;">
                            <div class="progress" style="height: 5px;">
                                <div id="strengthBar" class="progress-bar" role="progressbar" style="width: 0%"></div>
                            </div>
                            <small id="strengthText" class="text-muted"></small>
                        </div>
                    </div>

                    <!-- Confirm New Password -->
                    <div class="mb-4">
                        <label for="confirmPassword" class="form-label">
                            <i class="bi bi-key-fill me-1"></i>Confirm New Password <span class="text-danger">*</span>
                        </label>
                        <div class="input-group">
                            <input type="password" class="form-control" id="confirmPassword"
                                   name="confirmPassword" required minlength="6"
                                   placeholder="Confirm new password">
                            <button class="btn btn-outline-secondary toggle-password" type="button"
                                    data-target="confirmPassword" tabindex="-1">
                                <i class="bi bi-eye"></i>
                            </button>
                        </div>
                        <div id="matchMessage" class="form-text" style="display: none;"></div>
                    </div>

                    <!-- Buttons -->
                    <div class="d-flex justify-content-between">
                        <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-outline-secondary">
                            <i class="bi bi-arrow-left me-1"></i>Cancel
                        </a>
                        <button type="submit" class="btn btn-primary" id="submitBtn">
                            <i class="bi bi-check-lg me-1"></i>Change Password
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>

<script>
    document.addEventListener('DOMContentLoaded', function () {
        // Toggle password visibility
        document.querySelectorAll('.toggle-password').forEach(function (btn) {
            btn.addEventListener('click', function () {
                var targetId = this.getAttribute('data-target');
                var input = document.getElementById(targetId);
                var icon = this.querySelector('i');
                if (input.type === 'password') {
                    input.type = 'text';
                    icon.classList.remove('bi-eye');
                    icon.classList.add('bi-eye-slash');
                } else {
                    input.type = 'password';
                    icon.classList.remove('bi-eye-slash');
                    icon.classList.add('bi-eye');
                }
            });
        });

        // Password strength indicator
        var newPasswordInput = document.getElementById('newPassword');
        var strengthBar = document.getElementById('strengthBar');
        var strengthText = document.getElementById('strengthText');
        var strengthDiv = document.getElementById('passwordStrength');

        newPasswordInput.addEventListener('input', function () {
            var password = this.value;
            if (password.length === 0) {
                strengthDiv.style.display = 'none';
                return;
            }
            strengthDiv.style.display = 'block';
            var strength = 0;
            if (password.length >= 6) strength += 25;
            if (password.length >= 10) strength += 25;
            if (/[A-Z]/.test(password) && /[a-z]/.test(password)) strength += 25;
            if (/[0-9]/.test(password) || /[^A-Za-z0-9]/.test(password)) strength += 25;

            strengthBar.style.width = strength + '%';
            if (strength <= 25) {
                strengthBar.className = 'progress-bar bg-danger';
                strengthText.textContent = 'Weak';
                strengthText.className = 'text-danger';
            } else if (strength <= 50) {
                strengthBar.className = 'progress-bar bg-warning';
                strengthText.textContent = 'Fair';
                strengthText.className = 'text-warning';
            } else if (strength <= 75) {
                strengthBar.className = 'progress-bar bg-info';
                strengthText.textContent = 'Good';
                strengthText.className = 'text-info';
            } else {
                strengthBar.className = 'progress-bar bg-success';
                strengthText.textContent = 'Strong';
                strengthText.className = 'text-success';
            }

            checkMatch();
        });

        // Password match check
        var confirmInput = document.getElementById('confirmPassword');
        var matchMessage = document.getElementById('matchMessage');

        confirmInput.addEventListener('input', checkMatch);

        function checkMatch() {
            var newPass = newPasswordInput.value;
            var confirmPass = confirmInput.value;
            if (confirmPass.length === 0) {
                matchMessage.style.display = 'none';
                return;
            }
            matchMessage.style.display = 'block';
            if (newPass === confirmPass) {
                matchMessage.innerHTML = '<i class="bi bi-check-circle-fill text-success me-1"></i><span class="text-success">Passwords match</span>';
            } else {
                matchMessage.innerHTML = '<i class="bi bi-x-circle-fill text-danger me-1"></i><span class="text-danger">Passwords do not match</span>';
            }
        }

        // Form validation
        document.getElementById('changePasswordForm').addEventListener('submit', function (e) {
            var currentPassword = document.getElementById('currentPassword').value.trim();
            var newPassword = newPasswordInput.value;
            var confirmPassword = confirmInput.value;

            if (!currentPassword || !newPassword || !confirmPassword) {
                e.preventDefault();
                showAlert('danger', 'All fields are required.');
                return;
            }

            if (newPassword.length < 6) {
                e.preventDefault();
                showAlert('danger', 'New password must be at least 6 characters long.');
                return;
            }

            if (newPassword !== confirmPassword) {
                e.preventDefault();
                showAlert('danger', 'New password and confirmation do not match.');
                return;
            }
        });

        function showAlert(type, message) {
            var existingAlerts = document.querySelectorAll('.card-body > .alert');
            existingAlerts.forEach(function (a) { a.remove(); });

            var alertDiv = document.createElement('div');
            alertDiv.className = 'alert alert-' + type + ' alert-dismissible fade show d-flex align-items-center';
            alertDiv.setAttribute('role', 'alert');
            var icon = type === 'danger' ? 'exclamation-triangle-fill' : 'check-circle-fill';
            alertDiv.innerHTML = '<i class="bi bi-' + icon + ' me-2"></i><div>' + message + '</div>' +
                '<button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>';
            var cardBody = document.querySelector('.card-body');
            cardBody.insertBefore(alertDiv, cardBody.firstChild);
        }
    });
</script>

<%@ include file="/WEB-INF/views/includes/footer.jsp" %>
