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
    <title>UniConsult - Student Booking</title>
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
            <a href="StudentAppointmentController?action=list" class="active">Booking</a>
            <a href="TaskController?action=studentList">Task Progress</a>
            <a href="LecturerController?action=studentView">Lecturer Info</a>
            <a href="AuthController?action=logout">Logout</a>
        </div>
    </div>

    <div class="container">
        <div class="page-header">
            <h2>Book Consultation Appointment</h2>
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

        <!-- Supervisor Timetable Slots with Date Selection -->
        <div class="card">
            <c:choose>
                <c:when test="${empty lecturer}">
                    <h3>Supervisor Available Timetable Slots</h3>
                    <p>You have not been assigned a supervisor yet. You will be able to book consultation slots once a lecturer assigns you.</p>
                </c:when>
                <c:otherwise>
                    <h3>Supervisor Available Timetable Slots (<c:out value="${lecturer.lecturerName}" />)</h3>
                    <form action="StudentAppointmentController" method="get" class="filter-bar">
                        <input type="hidden" name="action" value="list">
                        <div class="form-group">
                            <label>Choose Available Date</label>
                            <select name="filterDate">
                                <option value="ALL" ${selectedDate == 'ALL' ? 'selected' : ''}>All Available Dates</option>
                                <c:forEach var="d" items="${availableDates}">
                                    <fmt:formatDate var="dStr" value="${d}" pattern="yyyy-MM-dd" />
                                    <option value="${dStr}" ${selectedDate == dStr ? 'selected' : ''}>
                                        <fmt:formatDate value="${d}" pattern="yyyy-MM-dd (EEEE)" />
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                        <button type="submit" class="btn btn-primary btn-sm">Check Slots</button>
                    </form>

                    <div class="table-wrap">
                        <table>
                            <thead>
                                <tr>
                                    <th>Date</th>
                                    <th>Time Slot</th>
                                    <th>Mode</th>
                                    <th>Status</th>
                                    <th>Discussion Topic & Book</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:choose>
                                    <c:when test="${empty availableSlots}">
                                        <tr>
                                            <td colspan="5">No available upcoming consultation slots right now.</td>
                                        </tr>
                                    </c:when>
                                    <c:otherwise>
                                        <c:forEach var="s" items="${availableSlots}">
                                            <tr>
                                                <td><fmt:formatDate value="${s.appointmentDate}" pattern="yyyy-MM-dd" /></td>
                                                <td>
                                                    <fmt:formatDate value="${s.appointmentStartTime}" pattern="hh:mm a" /> -
                                                    <fmt:formatDate value="${s.appointmentEndTime}" pattern="hh:mm a" />
                                                </td>
                                                <td><c:out value="${s.appointmentMode}" /></td>
                                                <td><span class="badge badge-available">AVAILABLE</span></td>
                                                <td>
                                                    <form action="StudentAppointmentController" method="post" class="inline-actions">
                                                        <input type="hidden" name="action" value="book">
                                                        <input type="hidden" name="appointmentId" value="${s.appointmentId}">
                                                        <input type="text" name="saTopic" class="inline-input" placeholder="Enter topic..." required>
                                                        <button type="submit" class="btn btn-primary btn-sm">Book Appointment</button>
                                                    </form>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </c:otherwise>
                                </c:choose>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>

        <!-- My Booking Status & Cancel Option -->
        <div class="card">
            <h3>My Bookings & Status</h3>
            <div class="table-wrap">
                <table>
                    <thead>
                        <tr>
                            <th>Date & Time</th>
                            <th>Mode</th>
                            <th>Topic</th>
                            <th>Booking Status</th>
                            <th>Lecturer Remark</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${empty bookings}">
                                <tr>
                                    <td colspan="6">You have no bookings yet.</td>
                                </tr>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="b" items="${bookings}">
                                    <fmt:formatDate var="bookingDateStr" value="${b.appointmentDate}" pattern="yyyy-MM-dd" />
                                    <tr>
                                        <td>
                                            <fmt:formatDate value="${b.appointmentDate}" pattern="yyyy-MM-dd" />
                                            (<fmt:formatDate value="${b.appointmentStartTime}" pattern="hh:mm a" />)
                                        </td>
                                        <td><c:out value="${b.appointmentMode}" /></td>
                                        <td><c:out value="${b.saTopic}" /></td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${b.saBookingStatus == 'PENDING'}">
                                                    <span class="badge badge-pending">PENDING</span>
                                                </c:when>
                                                <c:when test="${b.saBookingStatus == 'APPROVED'}">
                                                    <span class="badge badge-approved">APPROVED</span>
                                                </c:when>
                                                <c:when test="${b.saBookingStatus == 'REJECTED'}">
                                                    <span class="badge" style="background:#fce8e6; color:#a50e0e;">REJECTED</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge" style="background:#f3f4f6; color:#4b5563;"><c:out value="${b.saBookingStatus}" /></span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${not empty b.saRemark}">
                                                    <c:out value="${b.saRemark}" />
                                                </c:when>
                                                <c:when test="${b.saBookingStatus == 'PENDING'}">
                                                    <em>Awaiting approval</em>
                                                </c:when>
                                                <c:otherwise>
                                                    <em>—</em>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${(b.saBookingStatus == 'PENDING' || b.saBookingStatus == 'APPROVED') && bookingDateStr >= todayStr}">
                                                    <form action="StudentAppointmentController" method="post" style="display:inline;" onsubmit="return confirm('Cancel this booking?');">
                                                        <input type="hidden" name="action" value="cancel">
                                                        <input type="hidden" name="studentAppointmentId" value="${b.studentAppointmentId}">
                                                        <button type="submit" class="btn btn-danger btn-sm">Cancel Booking</button>
                                                    </form>
                                                </c:when>
                                                <c:otherwise>
                                                    <em>—</em>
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