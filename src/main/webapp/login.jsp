<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>UniConsult - Login</title>
    <link rel="stylesheet" href="style.css">
    <link rel="icon" type="image/jpeg" href="${pageContext.request.contextPath}/images/UniConsult_Logo_4.jpeg">
</head>
<body>
    <div class="auth-wrapper">
		<img src="${pageContext.request.contextPath}/images/UniConsult_Logo_4.jpeg" alt="UniConsult Logo" class="auth-logo">
		<p class="subtitle">FYP Lecturer Appointment Booking System</p>

        <c:if test="${not empty sessionScope.successMsg}">
            <div style="padding:10px 12px; margin-bottom:14px; border-radius:6px; background:#e6f4ea; color:#1e4620; border:1px solid #b7dfbf;">
                <c:out value="${sessionScope.successMsg}" />
            </div>
            <c:remove var="successMsg" scope="session" />
        </c:if>

        <c:if test="${not empty errorMsg}">
            <div style="padding:10px 12px; margin-bottom:14px; border-radius:6px; background:#fce8e6; color:#a50e0e; border:1px solid #f5c2c0;">
                <c:out value="${errorMsg}" />
            </div>
        </c:if>

        <form action="AuthController" method="post">
            <input type="hidden" name="action" value="login">
            <div class="form-group">
                <label>Institutional Email</label>
                <input type="email" name="email" value="<c:out value='${param.email}'/>" placeholder="e.g. 2024567890@student.uitm.edu.my" required>
            </div>
            <div class="form-group">
                <label>Password</label>
                <input type="password" name="password" placeholder="Enter your password" required>
            </div>
            <button type="submit" class="btn btn-primary btn-block">Login</button>
        </form>

        <p class="auth-footer">
            Don't have an account? <a href="AuthController?action=registerPage">Register Account</a>
        </p>
    </div>
</body>
</html>