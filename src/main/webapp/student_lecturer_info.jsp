<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:if test="${sessionScope.role != 'STUDENT'}">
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
			alt="UniConsult" class="nav-logo"> <span>UniConsult | Student</span>
		</a>
        <div class="nav-links">
            <a href="DashboardController">Dashboard</a>
            <a href="StudentAppointmentController?action=list">Booking</a>
            <a href="TaskController?action=studentList">Task Progress</a>
            <a href="LecturerController?action=studentView" class="active">Lecturer Info</a>
            <a href="AuthController?action=logout">Logout</a>
        </div>
    </div>

    <div class="container">
        <div class="page-header">
            <h2>Assigned Lecturer Information</h2>
        </div>

        <c:if test="${not empty errorMsg}">
            <div style="padding:10px 12px; margin-bottom:14px; border-radius:6px; background:#fce8e6; color:#a50e0e; border:1px solid #f5c2c0;">
                <c:out value="${errorMsg}" />
            </div>
        </c:if>

        <div class="card">
            <h3>Supervisor Contact & Office Details</h3>
            <c:choose>
                <c:when test="${empty lecturer}">
                    <p>You have not been assigned a supervisor yet. Please contact your FYP lecturer or check back later.</p>
                </c:when>
                <c:otherwise>
                    <div class="info-list">
                        <p><strong>Name:</strong> <c:out value="${lecturer.lecturerName}" /></p>
                        <p><strong>Staff ID:</strong> <c:out value="${lecturer.staffId}" /></p>
                        <p><strong>Faculty:</strong> Faculty of Computer and Mathematical Sciences (FSKM)</p>
                        <p><strong>Email:</strong> <c:out value="${lecturer.lecturerEmail}" /></p>
                        <p>
                            <strong>Phone Number:</strong>
                            <c:choose>
                                <c:when test="${not empty lecturer.lecturerPhoneNum}">
                                    <c:out value="${lecturer.lecturerPhoneNum}" />
                                </c:when>
                                <c:otherwise>Not provided yet</c:otherwise>
                            </c:choose>
                        </p>
                        <p>
                            <strong>Office Location:</strong>
                            <c:choose>
                                <c:when test="${not empty lecturer.lecturerOfficeNum}">
                                    <c:out value="${lecturer.lecturerOfficeNum}" />
                                </c:when>
                                <c:otherwise>Not provided yet</c:otherwise>
                            </c:choose>
                        </p>
                        <p>
                            <strong>Online Consultation Link:</strong>
                            <c:choose>
                                <c:when test="${not empty lecturer.lecturerMeetingLink}">
                                    <a href="<c:out value='${lecturer.lecturerMeetingLink}' />" target="_blank" rel="noopener noreferrer">
                                        <c:out value="${lecturer.lecturerMeetingLink}" />
                                    </a>
                                </c:when>
                                <c:otherwise>Not provided yet</c:otherwise>
                            </c:choose>
                        </p>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</body>
</html>