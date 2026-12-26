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
    <title>UniConsult - Student Dashboard</title>
    <link rel="stylesheet" href="style.css">
    <link rel="icon" type="image/jpeg" href="${pageContext.request.contextPath}/images/UniConsult_Logo_5.jpeg">
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
</head>
<body>
    <div class="navbar">
        <a href="DashboardController" class="brand"> <img
			src="${pageContext.request.contextPath}/images/UniConsult_Logo_5.jpeg"
			alt="UniConsult" class="nav-logo"> <span>UniConsult | Student</span>
		</a>
        <div class="nav-links">
            <a href="DashboardController" class="active">Dashboard</a>
            <a href="StudentAppointmentController?action=list">Booking</a>
            <a href="TaskController?action=studentList">Task Progress</a>
            <a href="LecturerController?action=studentView">Lecturer Info</a>
            <a href="AuthController?action=logout">Logout</a>
        </div>
    </div>

    <div class="container">
		<div class="page-header">
			<h2>Student Dashboard</h2>
			<p class="welcome-text">
				<span class="avatar-initials"> <c:out
						value="${not empty sessionScope.userName ? fn:toUpperCase(fn:substring(sessionScope.userName, 0, 1)) : 'S'}" />
				</span> Welcome, <strong><c:out value="${sessionScope.userName}" /></strong>
			</p>
		</div>
		<c:if test="${not empty errorMsg}">
            <div style="padding:10px 12px; margin-bottom:14px; border-radius:6px; background:#fce8e6; color:#a50e0e; border:1px solid #f5c2c0;">
                <c:out value="${errorMsg}" />
            </div>
        </c:if>

        <div class="grid-3">
            <div class="card stat-card">
                <h3>Assigned Supervisor</h3>
                <p class="stat-value-text">
                    <c:choose>
                        <c:when test="${not empty student.lecturerName}">
                            <c:out value="${student.lecturerName}" />
                        </c:when>
                        <c:otherwise>Not Assigned Yet</c:otherwise>
                    </c:choose>
                </p>
            </div>
            <div class="card stat-card">
                <h3>Approved Bookings</h3>
                <p><c:out value="${approvedBookings}" /></p>
            </div>
            <div class="card stat-card">
                <h3>My Tasks Completed</h3>
                <p><c:out value="${taskCounts[2] + taskCounts[3]}" /> / <c:out value="${taskCounts[0] + taskCounts[1] + taskCounts[2] + taskCounts[3]}" /></p>
            </div>
        </div>

		<div class="card">
		<h3>My FYP Task Progress</h3>
		<div class="chart-box" id="stuTaskWrap">
			<canvas id="stuTaskChart"></canvas>
		</div>
	</div>

		<div class="card">
            <h3>My FYP Overview</h3>
            <div class="info-list">
                <p>
                    <strong>Project Title:</strong>
                    <c:choose>
                        <c:when test="${not empty student.studentFypTitle}">
                            <c:out value="${student.studentFypTitle}" />
                        </c:when>
                        <c:otherwise>Not set yet</c:otherwise>
                    </c:choose>
                </p>
                <p>
                    <strong>Upcoming Consultation:</strong>
                    <c:choose>
                        <c:when test="${not empty nextAppointment}">
                            <c:out value="${nextAppointment.appointmentDate}" />
                            at <c:out value="${nextAppointment.appointmentStartTime}" />
                            (<c:out value="${nextAppointment.appointmentMode}" />)
                        </c:when>
                        <c:otherwise>No upcoming approved consultation</c:otherwise>
                    </c:choose>
                </p>
                <p>
                    <strong>Task Summary:</strong>
                    Pending: <c:out value="${taskCounts[0]}" /> |
                    In Progress: <c:out value="${taskCounts[1]}" /> |
                    Completed: <c:out value="${taskCounts[2]}" /> |
                    Verified: <c:out value="${taskCounts[3]}" />
                </p>
            </div>
        </div>
    </div>
    
   <script>
		(function () {
			const showFallback = (wrapId, msg) => {
				document.getElementById(wrapId).outerHTML = '<div class="chart-empty">' + msg + '</div>';
			};
	
			if (typeof Chart === 'undefined') {
				showFallback('stuTaskWrap', 'Chart library failed to load (check internet connection).');
				return;
			}
	
			const taskData = [
				${empty taskCounts[0] ? 0 : taskCounts[0]},
				${empty taskCounts[1] ? 0 : taskCounts[1]},
				${empty taskCounts[2] ? 0 : taskCounts[2]},
				${empty taskCounts[3] ? 0 : taskCounts[3]}
			];
	
			if (taskData.reduce((a, b) => a + b, 0) === 0) {
				showFallback('stuTaskWrap', 'No FYP tasks created yet.');
			} else {
				new Chart(document.getElementById('stuTaskChart'), {
					type: 'doughnut',
					data: {
						labels: ['Pending', 'In Progress', 'Completed', 'Verified'],
						datasets: [{
							data: taskData,
							backgroundColor: ['#f59e0b', '#6355c7', '#3b82f6', '#10b981'],
							borderColor: 'rgba(255, 255, 255, 0.9)',
							borderWidth: 2
						}]
					},
					options: {
						responsive: true,
						maintainAspectRatio: false,
						cutout: '62%',
						plugins: {
							legend: { position: 'bottom', labels: { color: '#4c4966', padding: 14 } }
						}
					}
				});
			}
		})();
	</script>
</body>
</html>