<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>UniConsult - Register Account</title>
    <link rel="stylesheet" href="style.css">
    <link rel="icon" type="image/jpeg" href="${pageContext.request.contextPath}/images/UniConsult_Logo_4.jpeg">
</head>
<body>
    <div class="auth-wrapper">
		<img
			src="${pageContext.request.contextPath}/images/UniConsult_Logo_4.jpeg"
			alt="UniConsult Logo" class="auth-logo-sm">
		<h2>Register Account</h2>
		<p class="subtitle">UniConsult: Lecturer Appointment Booking System</p>

        <c:if test="${not empty errorMsg}">
            <div style="padding:10px 12px; margin-bottom:14px; border-radius:6px; background:#fce8e6; color:#a50e0e; border:1px solid #f5c2c0;">
                <c:out value="${errorMsg}" />
            </div>
        </c:if>

        <form action="AuthController" method="post">
            <input type="hidden" name="action" value="register">
            <div class="form-group">
                <label>Register As</label>
                <select name="role" required>
                    <c:choose>
                        <c:when test="${param.role == 'LECTURER'}">
                            <option value="STUDENT">Student</option>
                            <option value="LECTURER" selected>Lecturer (Supervisor)</option>
                        </c:when>
                        <c:otherwise>
                            <option value="STUDENT" selected>Student</option>
                            <option value="LECTURER">Lecturer (Supervisor)</option>
                        </c:otherwise>
                    </c:choose>
                </select>
            </div>
            <div class="form-group">
                <label>Matric ID / Staff ID</label>
                <input type="text" name="idValue" value="<c:out value='${param.idValue}'/>" placeholder="e.g. 2024567890 or STF1021" required>
            </div>
            <div class="form-group">
                <label>Full Name</label>
                <input type="text" name="fullName" value="<c:out value='${param.fullName}'/>" placeholder="e.g. Muhammad Amirul Bin Azman" required>
            </div>
            <div class="form-group">
                <label>UiTM Institutional Email</label>
                <input type="email" name="email" value="<c:out value='${param.email}'/>" placeholder="e.g. 2024567890@student.uitm.edu.my" required>
            </div>
            <div class="form-group">
                <label>Password</label>
                <input type="password" name="password" minlength="6" placeholder="Create password (min. 6 characters)" required>
            </div>
            <div class="form-group">
                <label>Confirm Password</label>
                <input type="password" name="confirmPassword" minlength="6" placeholder="Re-enter password" required>
            </div>
            <button type="submit" class="btn btn-primary btn-block">Register Account</button>
        </form>

        <p class="auth-footer">
            Already have an account? <a href="AuthController?action=loginPage">Login here</a>
        </p>
    </div>
</body>
</html>