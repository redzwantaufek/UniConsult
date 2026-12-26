<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:if test="${sessionScope.role != 'LECTURER'}">
    <c:redirect url="AuthController?action=loginPage" />
</c:if>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>UniConsult - View & Comment Student Tasks</title>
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
            <a href="TaskController?action=lecturerList" class="active">Tasks</a>
            <a href="LecturerController?action=profile">Information</a>
            <a href="AuthController?action=logout">Logout</a>
        </div>
    </div>

    <div class="container">
        <div class="page-header">
            <h2>Student FYP Tasks & Supervisor Feedback</h2>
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
            <h3>Filter Tasks by Student</h3>
            <form action="TaskController" method="get" class="filter-bar">
                <input type="hidden" name="action" value="lecturerList">
                <div class="form-group">
                    <label>Select Supervised Student</label>
                    <select name="filterStudent">
                        <option value="ALL" ${selectedStudent == 'ALL' ? 'selected' : ''}>All Supervised Students</option>
                        <c:forEach var="ms" items="${myStudents}">
                            <option value="<c:out value='${ms.studentMatric}' />" ${selectedStudent == ms.studentMatric ? 'selected' : ''}>
                                <c:out value="${ms.studentName}" /> (<c:out value="${ms.studentMatric}" />)
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <button type="submit" class="btn btn-primary btn-sm">View Tasks</button>
                <a href="TaskController?action=lecturerList" class="btn btn-secondary btn-sm">Reset</a>
            </form>

            <div class="table-wrap">
                <table>
                    <thead>
                        <tr>
                            <th>Student</th>
                            <th>Task Title & Description</th>
                            <th>Target Date</th>
                            <th>Task Status</th>
                            <th>Supervisor Comment & Review</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${empty tasks}">
                                <tr>
                                    <td colspan="5">No tasks found for your supervised students.</td>
                                </tr>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="t" items="${tasks}">
                                    <tr>
                                        <td>
                                            <c:out value="${t.studentName}" /><br>
                                            <small><c:out value="${t.studentMatric}" /></small>
                                        </td>
                                        <td>
                                            <strong><c:out value="${t.taskTitle}" /></strong>
                                            <c:if test="${not empty t.taskDescription}">
                                                <br><small><c:out value="${t.taskDescription}" /></small>
                                            </c:if> 
                                            <c:choose>
												<c:when test="${not empty t.submissionLink}">
													<br>
													<small><strong>Submission:</strong> <a href="<c:out value='${t.submissionLink}' />"target="_blank" rel="noopener noreferrer">Open Submission</a> </small>
												</c:when>
												<c:otherwise>
													<br>
													<small><em>No submission link</em></small>
												</c:otherwise>
											</c:choose>
										</td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${not empty t.taskTargetDate}">
                                                    <fmt:formatDate value="${t.taskTargetDate}" pattern="yyyy-MM-dd" />
                                                </c:when>
                                                <c:otherwise><em>—</em></c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${t.taskStatus == 'VERIFIED'}">
                                                    <span class="badge badge-approved">VERIFIED</span>
                                                </c:when>
                                                <c:when test="${t.taskStatus == 'COMPLETED'}">
                                                    <span class="badge badge-completed">COMPLETED</span>
                                                </c:when>
                                                <c:when test="${t.taskStatus == 'IN PROGRESS'}">
                                                    <span class="badge badge-inprogress">IN PROGRESS</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge badge-pending"><c:out value="${t.taskStatus}" /></span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <c:if test="${not empty t.svComment}">
                                                <div class="comment-box" style="margin-bottom:6px;">
                                                    <strong>Comment:</strong> <c:out value="${t.svComment}" />
                                                </div>
                                            </c:if>
                                            <form action="TaskController" method="post">
                                                <input type="hidden" name="action" value="reviewTask">
                                                <input type="hidden" name="taskId" value="${t.taskId}">
                                                <input type="hidden" name="filterStudent" value="<c:out value='${selectedStudent}' />">
                                                <input type="text" name="svComment" class="inline-input inline-input-wide"
                                                       value="<c:out value='${t.svComment}' />"
                                                       placeholder="Write feedback comment...">
                                                <div class="inline-actions" style="margin-top:6px;">
                                                    <button type="submit" name="reviewAction" value="comment" class="btn btn-primary btn-sm">Post Comment</button>
                                                    <c:if test="${t.taskStatus != 'VERIFIED'}">
                                                        <button type="submit" name="reviewAction" value="verify" class="btn btn-success btn-sm"
                                                                onclick="return confirm('Mark this task as VERIFIED? Students will no longer be able to edit or delete it.');">
                                                            Mark Verified
                                                        </button>
                                                    </c:if>
                                                </div>
                                            </form>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</body>
</html>