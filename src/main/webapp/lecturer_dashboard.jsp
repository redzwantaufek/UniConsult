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
    <title>UniConsult - Lecturer Dashboard</title>
    <link rel="stylesheet" href="style.css">
    <link rel="icon" type="image/jpeg" href="${pageContext.request.contextPath}/images/UniConsult_Logo_5.jpeg">
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
</head>
<body>
    <div class="navbar">
       <a href="DashboardController" class="brand"> <img
			src="${pageContext.request.contextPath}/images/UniConsult_Logo_5.jpeg"
			alt="UniConsult" class="nav-logo"> <span>UniConsult | Lecturer</span>
		</a>
        <div class="nav-links">
            <a href="DashboardController" class="active">Dashboard</a>
            <a href="StudentController?action=lecturerList">Manage Student</a>
            <a href="AppointmentController?action=list">Booking</a>
            <a href="TaskController?action=lecturerList">Tasks</a>
            <a href="LecturerController?action=profile">Information</a>
            <a href="AuthController?action=logout">Logout</a>
        </div>
    </div>

    <div class="container">
		<div class="page-header">
			<h2>Lecturer Dashboard</h2>
			<p class="welcome-text">
				<span class="avatar-initials"> <c:out
						value="${not empty sessionScope.userName ? fn:toUpperCase(fn:substring(sessionScope.userName, 0, 1)) : 'L'}" />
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
                <h3>Supervised Students</h3>
                <p><c:out value="${totalStudents}" /></p>
            </div>
            <div class="card stat-card">
                <h3>Pending Bookings</h3>
                <p><c:out value="${pendingBookings}" /></p>
            </div>
            <div class="card stat-card">
                <h3>Active Student Tasks</h3>
                <p><c:out value="${activeTasks}" /></p>
            </div>
        </div>

		<div class="card">
		<h3>Supervisees' Task Progress</h3>
		<div class="chart-box" id="lecTaskWrap">
			<canvas id="lecTaskChart"></canvas>
		</div>
	</div>

		<div class="card">
            <h3>Upcoming Approved Consultations</h3>
            <div class="table-wrap">
                <table>
                    <thead>
                        <tr>
                            <th>Date & Time</th>
                            <th>Student</th>
                            <th>Topic</th>
                            <th>Mode</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${empty upcomingAppointments}">
                                <tr>
                                    <td colspan="4">No upcoming approved consultations.</td>
                                </tr>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="b" items="${upcomingAppointments}">
                                    <tr>
                                        <td>
                                            <c:out value="${b.appointmentDate}" />
                                            (<c:out value="${b.appointmentStartTime}" /> - <c:out value="${b.appointmentEndTime}" />)
                                        </td>
                                        <td>
                                            <c:out value="${b.studentName}" />
                                            (<c:out value="${b.studentMatric}" />)
                                        </td>
                                        <td><c:out value="${b.saTopic}" /></td>
                                        <td><c:out value="${b.appointmentMode}" /></td>
                                    </tr>
                                </c:forEach>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
    
	<script>
		(function () {
			const showFallback = (wrapId, msg) => {
				document.getElementById(wrapId).outerHTML = '<div class="chart-empty">' + msg + '</div>';
			};
	
			if (typeof Chart === 'undefined') {
				showFallback('lecTaskWrap', 'Chart library failed to load (check internet connection).');
				return;
			}
	
			const studentLabels = [${empty superviseeChart ? '' : superviseeChart[0]}];
			const pendingData   = [${empty superviseeChart ? '' : superviseeChart[1]}];
			const progressData  = [${empty superviseeChart ? '' : superviseeChart[2]}];
			const completedData = [${empty superviseeChart ? '' : superviseeChart[3]}];
			const verifiedData  = [${empty superviseeChart ? '' : superviseeChart[4]}];
	
			const totalTasks = [...pendingData, ...progressData, ...completedData, ...verifiedData]
				.reduce((a, b) => a + b, 0);
	
			if (studentLabels.length === 0) {
				showFallback('lecTaskWrap', 'No supervised students assigned yet.');
				return;
			}
			if (totalTasks === 0) {
				showFallback('lecTaskWrap', 'No student tasks created yet.');
				return;
			}
	
			new Chart(document.getElementById('lecTaskChart'), {
				type: 'bar',
				data: {
					labels: studentLabels,
					datasets: [
						{ label: 'Pending',     data: pendingData,   backgroundColor: '#f59e0b', borderRadius: 4, maxBarThickness: 32 },
						{ label: 'In Progress', data: progressData,  backgroundColor: '#6355c7', borderRadius: 4, maxBarThickness: 32 },
						{ label: 'Completed',   data: completedData, backgroundColor: '#3b82f6', borderRadius: 4, maxBarThickness: 32 },
						{ label: 'Verified',    data: verifiedData,  backgroundColor: '#10b981', borderRadius: 4, maxBarThickness: 32 }
					]
				},
				options: {
					indexAxis: 'y',
					responsive: true,
					maintainAspectRatio: false,
					plugins: {
						legend: { position: 'bottom', labels: { color: '#4c4966', padding: 14 } }
					},
					scales: {
						x: { stacked: true, beginAtZero: true, ticks: { precision: 0, color: '#76738e' } },
						y: { stacked: true, ticks: { color: '#4c4966' }, grid: { display: false } }
					}
				}
			});
		})();
	</script>
</body>
</html>