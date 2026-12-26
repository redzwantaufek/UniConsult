<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:if test="${sessionScope.role != 'STUDENT'}">
    <c:redirect url="AuthController?action=loginPage" />
</c:if>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>UniConsult - Student Task Progress</title>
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
            <a href="TaskController?action=studentList" class="active">Task Progress</a>
            <a href="LecturerController?action=studentView">Lecturer Info</a>
            <a href="AuthController?action=logout">Logout</a>
        </div>
    </div>

    <div class="container">
        <div class="page-header">
            <h2>My FYP Task Progress</h2>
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

        <!-- Set / Update FYP Project Title -->
        <div class="card">
            <h3>My Final Year Project Title</h3>
            <form action="TaskController" method="post">
                <input type="hidden" name="action" value="updateFypTitle">
                <div class="form-group">
                    <label>Project Title</label>
                    <input type="text" name="studentFypTitle"
                           value="<c:out value='${student.studentFypTitle}' />"
                           placeholder="Enter your approved FYP project title..." required>
                </div>
                <button type="submit" class="btn btn-primary btn-sm">Save Project Title</button>
            </form>
        </div>

        <!-- Create / Edit Task Form -->
        <div class="card">
            <c:choose>
                <c:when test="${not empty editTask}">
                    <h3>Update FYP Task</h3>
                </c:when>
                <c:otherwise>
                    <h3>Create New FYP Task</h3>
                </c:otherwise>
            </c:choose>

            <form action="TaskController" method="post">
                <c:choose>
                    <c:when test="${not empty editTask}">
                        <input type="hidden" name="action" value="updateTask">
                        <input type="hidden" name="taskId" value="${editTask.taskId}">
                    </c:when>
                    <c:otherwise>
                        <input type="hidden" name="action" value="addTask">
                    </c:otherwise>
                </c:choose>

                <div class="form-grid">
                    <div class="form-group">
                        <label>Task Title</label>
                        <input type="text" name="taskTitle"
                               value="<c:out value='${editTask.taskTitle}' />"
                               placeholder="e.g. Implement Login & Session Servlet" required>
                    </div>
                    <div class="form-group">
                        <label>Target Completion Date</label>
                        <input type="date" name="taskTargetDate"
                               value="<c:if test='${not empty editTask and not empty editTask.taskTargetDate}'><fmt:formatDate value='${editTask.taskTargetDate}' pattern='yyyy-MM-dd' /></c:if>"
                               required>
                    </div>
                    <div class="form-group">
                        <label>Task Status</label>
                        <select name="taskStatus" required>
                            <option value="PENDING" ${empty editTask or editTask.taskStatus == 'PENDING' ? 'selected' : ''}>PENDING</option>
                            <option value="IN PROGRESS" ${editTask.taskStatus == 'IN PROGRESS' ? 'selected' : ''}>IN PROGRESS</option>
                            <option value="COMPLETED" ${editTask.taskStatus == 'COMPLETED' ? 'selected' : ''}>COMPLETED</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label>Task Description</label>
                        <input type="text" name="taskDescription"
                               value="<c:out value='${editTask.taskDescription}' />"
                               placeholder="Brief notes on what needs to be done">
                    </div>
					<div class="form-group" style="grid-column: 1/-1;">
						<label>Submission Link (Optional — Google Drive / OneDrive
							/ GitHub)</label> <input type="url" name="submissionLink" maxlength="500"
							value="<c:out value='${editTask.submissionLink}' />"
							placeholder="e.g. https://drive.google.com/file/d/...">
					</div>
				</div>

                <c:choose>
                    <c:when test="${not empty editTask}">
                        <button type="submit" class="btn btn-primary">Update Task</button>
                        <a href="TaskController?action=studentList" class="btn" style="margin-left:8px;">Cancel</a>
                    </c:when>
                    <c:otherwise>
                        <button type="submit" class="btn btn-primary">Create Task</button>
                    </c:otherwise>
                </c:choose>
            </form>
        </div>

        <!-- View Tasks, Comments, Edit & Delete -->
        <div class="card">
            <h3>My Task List & Supervisor Comments</h3>
            <div class="table-wrap">
                <table>
                    <thead>
                        <tr>
                            <th>Task Title & Description</th>
                            <th>Target Date</th>
                            <th>Status</th>
                            <th>Supervisor Comment</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${empty tasks}">
                                <tr>
                                    <td colspan="5">No tasks added yet. Create your first FYP task above.</td>
                                </tr>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="t" items="${tasks}">
                                    <tr>
                                        <td>
                                            <strong><c:out value="${t.taskTitle}" /></strong>
                                            <c:if test="${not empty t.taskDescription}">
                                                <br><small><c:out value="${t.taskDescription}" /></small>
                                            </c:if>
                                            <c:if
												test="${not empty t.submissionLink}">
												<br>
												<small><strong>Submission:</strong> <a
													href="<c:out value='${t.submissionLink}' />"
													target="_blank" rel="noopener noreferrer">Open Link</a> </small>
											</c:if>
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
                                            <c:choose>
                                                <c:when test="${not empty t.svComment}">
                                                    <div class="comment-box"><c:out value="${t.svComment}" /></div>
                                                </c:when>
                                                <c:otherwise><em>No comments yet</em></c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${t.taskStatus == 'VERIFIED'}">
                                                    <button type="button" class="btn btn-secondary btn-sm" disabled>Locked</button>
                                                </c:when>
                                                <c:otherwise>
                                                    <a href="TaskController?action=editTask&taskId=${t.taskId}" class="btn btn-warning btn-sm">Edit</a>
                                                    <form action="TaskController" method="post" style="display:inline;" onsubmit="return confirm('Delete this task?');">
                                                        <input type="hidden" name="action" value="deleteTask">
                                                        <input type="hidden" name="taskId" value="${t.taskId}">
                                                        <button type="submit" class="btn btn-danger btn-sm">Delete</button>
                                                    </form>
                                                </c:otherwise>
                                            </c:choose>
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