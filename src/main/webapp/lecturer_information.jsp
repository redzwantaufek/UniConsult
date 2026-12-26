<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:if test="${sessionScope.role != 'LECTURER'}">
    <c:redirect url="AuthController?action=loginPage" />
</c:if>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>UniConsult - Lecturer Information</title>
    <link rel="stylesheet" href="style.css">
    <link rel="icon" type="image/jpeg" href="${pageContext.request.contextPath}/images/UniConsult_Logo_5.jpeg">
</head>
<body>
    <div class="navbar">
       <a href="DashboardController" class="brand"> <img
			src="${pageContext.request.contextPath}/images/UniConsult_Logo_5.jpeg"
			alt="UniConsult" class="nav-logo"> <span>UniConsult | Lecturer</span>
		</a>
        <div class="nav-links">
            <a href="DashboardController">Dashboard</a>
            <a href="StudentController?action=lecturerList">Manage Student</a>
            <a href="AppointmentController?action=list">Booking</a>
            <a href="TaskController?action=lecturerList">Tasks</a>
            <a href="LecturerController?action=profile" class="active">Information</a>
            <a href="AuthController?action=logout">Logout</a>
        </div>
    </div>

    <div class="container">
        <div class="page-header">
            <h2>Lecturer Information</h2>
        </div>

        <c:if test="${not empty sessionScope.successMsg}">
            <div style="padding:10px 12px; margin-bottom:14px; border-radius:6px; background:#e6f4ea; color:#1e4620; border:1px solid #b7dfbf;">
                <c:out value="${sessionScope.successMsg}" />
            </div>
            <c:remove var="successMsg" scope="session" />
        </c:if>

        <c:if test="${not empty sessionScope.errorMsg}">
            <div style="padding:10px 12px; margin-bottom:14px; border-radius:6px; background:#fce8e6; color:#a50e0e; border:1px solid #f5c2c0;">
                <c:out value="${sessionScope.errorMsg}" />
            </div>
            <c:remove var="errorMsg" scope="session" />
        </c:if>

        <c:if test="${not empty errorMsg}">
            <div style="padding:10px 12px; margin-bottom:14px; border-radius:6px; background:#fce8e6; color:#a50e0e; border:1px solid #f5c2c0;">
                <c:out value="${errorMsg}" />
            </div>
        </c:if>

        <div class="card">
            <h3>Edit Consultation & Contact Information</h3>
            <form action="LecturerController" method="post">
                <input type="hidden" name="action" value="updateProfile">
                <div class="form-grid">
                    <div class="form-group">
                        <label>Staff ID</label>
                        <input type="text" value="<c:out value='${lecturer.staffId}' />" readonly style="background:#f3f4f6; cursor:not-allowed;">
                    </div>
                    <div class="form-group">
                        <label>Full Name</label>
                        <input type="text" name="lecturerName" value="<c:out value='${lecturer.lecturerName}' />" required>
                    </div>
                    <div class="form-group">
                        <label>Email (Managed by Admin)</label>
                        <input type="email" value="<c:out value='${lecturer.lecturerEmail}' />" readonly style="background:#f3f4f6; cursor:not-allowed;">
                    </div>
                    <div class="form-group">
                        <label>Phone Number</label>
                        <input type="text" name="lecturerPhoneNum" value="<c:out value='${lecturer.lecturerPhoneNum}' />" placeholder="e.g. 06-264 5000 (Ext. 5123)">
                    </div>
                    <div class="form-group">
                        <label>Office Room Location</label>
                        <input type="text" name="lecturerOfficeNum" value="<c:out value='${lecturer.lecturerOfficeNum}' />" placeholder="e.g. Bilik Pensyarah B-14, FSKM UiTM Jasin">
                    </div>
                    <div class="form-group">
                        <label>Online Consultation Link</label>
                        <input type="url" name="lecturerMeetingLink" value="<c:out value='${lecturer.lecturerMeetingLink}' />" placeholder="e.g. https://meet.google.com/abc-defg-hij">
                    </div>
                </div>
                <button type="submit" class="btn btn-primary">Update Information</button>
            </form>
        </div>
    </div>
</body>
</html>