<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:if test="${sessionScope.role != 'ADMIN'}">
    <c:redirect url="AuthController?action=loginPage" />
</c:if>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>UniConsult - Admin Dashboard</title>
    <link rel="stylesheet" href="style.css">
    <link rel="icon" type="image/jpeg" href="${pageContext.request.contextPath}/images/UniConsult_Logo_5.jpeg">
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
</head>
<body>
	<div class="navbar">
		<a href="DashboardController" class="brand"> <img
			src="${pageContext.request.contextPath}/images/UniConsult_Logo_5.jpeg"
			alt="UniConsult" class="nav-logo"> <span>UniConsult |
				Admin</span>
		</a>
		<div class="nav-links">
			<a href="DashboardController" class="active">Dashboard</a> <a
				href="LecturerController?action=adminList">Manage Lecturer</a> <a
				href="StudentController?action=adminList">Manage Student</a> <a
				href="AdminController?action=list">Manage Admin</a> <a
				href="AuthController?action=logout">Logout</a>
		</div>
	</div>

	<div class="container">
		<div class="page-header">
			<h2>Admin Dashboard</h2>
			<p class="welcome-text">
				<span class="avatar-initials"> <c:out
						value="${not empty sessionScope.userName ? fn:toUpperCase(fn:substring(sessionScope.userName, 0, 1)) : 'U'}" />
				</span> Welcome, <strong><c:out value="${sessionScope.userName}" /></strong>
			</p>
		</div>
		<c:if test="${not empty errorMsg}">
			<div
				style="padding: 10px 12px; margin-bottom: 14px; border-radius: 6px; background: #fce8e6; color: #a50e0e; border: 1px solid #f5c2c0;">
				<c:out value="${errorMsg}" />
			</div>
		</c:if>

		<div class="grid-3">
			<div class="card stat-card">
				<h3>Total Lecturers</h3>
				<p>
					<c:out value="${totalLecturers}" />
				</p>
			</div>
			<div class="card stat-card">
				<h3>Total Students</h3>
				<p>
					<c:out value="${totalStudents}" />
				</p>
			</div>
			<div class="card stat-card">
				<h3>Total Admins</h3>
				<p>
					<c:out value="${totalAdmins}" />
				</p>
			</div>
		</div>

		<div class="charts-grid">
			<div class="card">
				<h3>System Bookings by Status</h3>
				<div class="chart-box" id="adminBookingWrap">
					<canvas id="adminBookingChart"></canvas>
				</div>
			</div>
			<div class="card">
				<h3>User Accounts Breakdown</h3>
				<div class="chart-box" id="adminUsersWrap">
					<canvas id="adminUsersChart"></canvas>
				</div>
			</div>
		</div>

		<div class="card">
			<h3>Recent Account Activity</h3>
			<div class="table-wrap">
				<table>
					<thead>
						<tr>
							<th>Date</th>
							<th>Role</th>
							<th>User</th>
							<th>Activity</th>
						</tr>
					</thead>
					<tbody>
						<c:choose>
							<c:when test="${empty recentActivity}">
								<tr>
									<td colspan="4">No account activity found.</td>
								</tr>
							</c:when>
							<c:otherwise>
								<c:forEach var="row" items="${recentActivity}">
									<tr>
										<td><c:out value="${row[0]}" /></td>
										<td><c:out value="${row[1]}" /></td>
										<td><c:out value="${row[2]}" /></td>
										<td><c:out value="${row[3]}" /></td>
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
	        showFallback('adminBookingWrap', 'Chart library failed to load (check internet connection).');
	        showFallback('adminUsersWrap', 'Chart library failed to load (check internet connection).');
	        return;
	    }
	
	    const bookingData = [
	        ${empty bookingCounts[0] ? 0 : bookingCounts[0]},
	        ${empty bookingCounts[1] ? 0 : bookingCounts[1]},
	        ${empty bookingCounts[2] ? 0 : bookingCounts[2]},
	        ${empty bookingCounts[3] ? 0 : bookingCounts[3]}
	    ];
	    const bookingTotal = bookingData.reduce((a, b) => a + b, 0);
	
	    if (bookingTotal === 0) {
	        showFallback('adminBookingWrap', 'No booking records yet.');
	    } else {
	        new Chart(document.getElementById('adminBookingChart'), {
	            type: 'doughnut',
	            data: {
	                labels: ['Pending', 'Approved', 'Rejected', 'Cancelled'],
	                datasets: [{
	                    data: bookingData,
	                    backgroundColor: ['#f59e0b', '#10b981', '#f43f5e', '#76738e'],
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
	
	    const userData = [
	        ${empty totalLecturers ? 0 : totalLecturers},
	        ${empty totalStudents ? 0 : totalStudents},
	        ${empty totalAdmins ? 0 : totalAdmins}
	    ];
	    const userTotal = userData.reduce((a, b) => a + b, 0);
	
	    if (userTotal === 0) {
	        showFallback('adminUsersWrap', 'No user accounts yet.');
	    } else {
	        new Chart(document.getElementById('adminUsersChart'), {
	            type: 'bar',
	            data: {
	                labels: ['Lecturers', 'Students', 'Admins'],
	                datasets: [{
	                    label: 'Accounts',
	                    data: userData,
	                    backgroundColor: ['#6355c7', '#3b82f6', '#2c1e4a'],
	                    borderRadius: 8,
	                    maxBarThickness: 56
	                }]
	            },
	            options: {
	                responsive: true,
	                maintainAspectRatio: false,
	                plugins: { legend: { display: false } },
	                scales: {
	                    y: { beginAtZero: true, ticks: { precision: 0, color: '#76738e' } },
	                    x: { ticks: { color: '#4c4966' }, grid: { display: false } }
	                }
	            }
	        });
	    }
	})();
</script>
</body>
</html>