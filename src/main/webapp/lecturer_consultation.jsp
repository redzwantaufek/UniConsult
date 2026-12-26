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
    <title>UniConsult - Manage Appointment & Timetable</title>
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
            <a href="AppointmentController?action=list" class="active">Booking</a>
            <a href="TaskController?action=lecturerList">Tasks</a>
            <a href="LecturerController?action=profile">Information</a>
            <a href="AuthController?action=logout">Logout</a>
        </div>
    </div>

    <div class="container">
        <div class="page-header">
            <h2>Consultation Timetable & Appointment Management</h2>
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

        <!-- Add / Edit Slot Form -->
        <div class="card">
            <c:choose>
                <c:when test="${not empty editSlot}">
                    <h3>Update Timetable Slot</h3>
                </c:when>
                <c:otherwise>
                    <h3>Add Available Timetable Slot</h3>
                </c:otherwise>
            </c:choose>

            <form action="AppointmentController" method="post">
                <c:choose>
                    <c:when test="${not empty editSlot}">
                        <input type="hidden" name="action" value="updateSlot">
                        <input type="hidden" name="appointmentId" value="${editSlot.appointmentId}">
                    </c:when>
                    <c:otherwise>
                        <input type="hidden" name="action" value="addSlot">
                    </c:otherwise>
                </c:choose>

                <div class="form-grid">
                    <div class="form-group">
                        <label>Select Date</label>
                        <input type="date" name="appointmentDate" min="${todayStr}"
                               value="<c:if test='${not empty editSlot}'><fmt:formatDate value='${editSlot.appointmentDate}' pattern='yyyy-MM-dd' /></c:if>"
                               required>
                    </div>
                    <div class="form-group">
                        <label>Mode</label>
                        <select name="appointmentMode" required>
                            <c:choose>
                                <c:when test="${editSlot.appointmentMode == 'Online'}">
                                    <option value="Physical">Physical</option>
                                    <option value="Online" selected>Online</option>
                                </c:when>
                                <c:otherwise>
                                    <option value="Physical" selected>Physical</option>
                                    <option value="Online">Online</option>
                                </c:otherwise>
                            </c:choose>
                        </select>
                    </div>
                    <div class="form-group">
                        <label>Start Time</label>
                        <input type="time" name="appointmentStartTime"
                               value="<c:if test='${not empty editSlot}'><fmt:formatDate value='${editSlot.appointmentStartTime}' pattern='HH:mm' /></c:if>"
                               required>
                    </div>
                    <div class="form-group">
                        <label>End Time</label>
                        <input type="time" name="appointmentEndTime"
                               value="<c:if test='${not empty editSlot}'><fmt:formatDate value='${editSlot.appointmentEndTime}' pattern='HH:mm' /></c:if>"
                               required>
                    </div>
                </div>

                <c:choose>
                    <c:when test="${not empty editSlot}">
                        <button type="submit" class="btn btn-primary">Update Slot</button>
                        <a href="AppointmentController?action=list" class="btn" style="margin-left:8px;">Cancel</a>
                    </c:when>
                    <c:otherwise>
                        <button type="submit" class="btn btn-primary">Add Slot</button>
                    </c:otherwise>
                </c:choose>
            </form>
        </div>

        <!-- Timetable Slots View with Date Picker Filter -->
        <div class="card">
            <h3>My Consultation Timetable Slots</h3>
            <form action="AppointmentController" method="get" class="filter-bar">
                <input type="hidden" name="action" value="list">
                <div class="form-group">
                    <label>Choose Date to View Slots</label>
                    <input type="date" name="filterDate" value="<c:out value='${filterDate}' />">
                </div>
                <button type="submit" class="btn btn-primary btn-sm">Filter Date</button>
                <a href="AppointmentController?action=list" class="btn btn-secondary btn-sm">Show All Dates</a>
            </form>

            <div class="table-wrap">
                <table>
                    <thead>
                        <tr>
                            <th>Date</th>
                            <th>Time Slot</th>
                            <th>Mode</th>
                            <th>Status</th>
                            <th>Actions (CRUD)</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${empty slots}">
                                <tr>
                                    <td colspan="5">No consultation slots found.</td>
                                </tr>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="s" items="${slots}">
                                    <tr>
                                        <td><fmt:formatDate value="${s.appointmentDate}" pattern="yyyy-MM-dd" /></td>
                                        <td>
                                            <fmt:formatDate value="${s.appointmentStartTime}" pattern="hh:mm a" /> -
                                            <fmt:formatDate value="${s.appointmentEndTime}" pattern="hh:mm a" />
                                        </td>
                                        <td><c:out value="${s.appointmentMode}" /></td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${s.appointmentStatus == 'AVAILABLE'}">
                                                    <span class="badge badge-available">AVAILABLE</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge badge-booked"><c:out value="${s.appointmentStatus}" /></span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${s.appointmentStatus == 'AVAILABLE'}">
                                                    <a href="AppointmentController?action=edit&appointmentId=${s.appointmentId}" class="btn btn-warning btn-sm">Edit</a>
                                                    <form action="AppointmentController" method="post" style="display:inline;" onsubmit="return confirm('Delete this consultation slot?');">
                                                        <input type="hidden" name="action" value="deleteSlot">
                                                        <input type="hidden" name="appointmentId" value="${s.appointmentId}">
                                                        <button type="submit" class="btn btn-danger btn-sm">Delete</button>
                                                    </form>
                                                </c:when>
                                                <c:otherwise>
                                                    <button type="button" class="btn btn-secondary btn-sm" disabled>Locked</button>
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

        <!-- Booking Approval Table -->
        <div class="card">
            <h3>Student Appointment Requests</h3>
            <div class="table-wrap">
                <table>
                    <thead>
                        <tr>
                            <th>Student</th>
                            <th>Date & Time</th>
                            <th>Topic</th>
                            <th>Status</th>
                            <th>Remark & Approval</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${empty bookings}">
                                <tr>
                                    <td colspan="5">No student booking requests yet.</td>
                                </tr>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="b" items="${bookings}">
                                    <tr>
                                        <td>
                                            <c:out value="${b.studentName}" />
                                            (<c:out value="${b.studentMatric}" />)
                                        </td>
                                        <td>
                                            <fmt:formatDate value="${b.appointmentDate}" pattern="yyyy-MM-dd" />
                                            (<fmt:formatDate value="${b.appointmentStartTime}" pattern="hh:mm a" />, <c:out value="${b.appointmentMode}" />)
                                        </td>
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
                                                <c:when test="${b.saBookingStatus == 'PENDING'}">
                                                    <form action="AppointmentController" method="post" class="inline-actions">
                                                        <input type="hidden" name="action" value="reviewBooking">
                                                        <input type="hidden" name="studentAppointmentId" value="${b.studentAppointmentId}">
                                                        <input type="text" name="saRemark" class="inline-input" placeholder="Remark...">
                                                        <button type="submit" name="decision" value="APPROVED" class="btn btn-success btn-sm">Approve</button>
                                                        <button type="submit" name="decision" value="REJECTED" class="btn btn-danger btn-sm" onclick="return confirm('Reject this booking? The slot will become available again.');">Reject</button>
                                                    </form>
                                                </c:when>
                                                <c:when test="${not empty b.saRemark}">
                                                    <c:out value="${b.saRemark}" />
                                                </c:when>
                                                <c:when test="${b.saBookingStatus == 'APPROVED'}">
                                                    <em>Confirmed</em>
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