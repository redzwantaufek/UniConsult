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
    <title>UniConsult - Manage FYP Students</title>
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
            <a href="StudentController?action=lecturerList" class="active">Manage Student</a>
            <a href="AppointmentController?action=list">Booking</a>
            <a href="TaskController?action=lecturerList">Tasks</a>
            <a href="LecturerController?action=profile">Information</a>
            <a href="AuthController?action=logout">Logout</a>
        </div>
    </div>

    <div class="container">
        <div class="page-header">
            <h2>Manage FYP Students</h2>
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

        <!-- Search & Select Registered Student Directory -->
        <div class="card">
            <h3>Find & Assign Registered Student</h3>
            <div class="filter-bar">
                <div class="form-group flex-1">
                    <label>Search Student by Matric ID or Name</label>
                    <input type="text" id="studentSearch" value="<c:out value='${keyword}' />" onkeyup="filterStudents()" placeholder="Type Matric ID (e.g. 2024112233) or Name (e.g. Ahmad Izzat)...">
                </div>
                <button type="button" class="btn btn-secondary btn-sm" onclick="resetSearch()">Reset</button>
            </div>

            <div class="table-wrap">
                <table id="registeredStudentTable">
                    <thead>
                        <tr>
                            <th>Matric ID</th>
                            <th>Student Name</th>
                            <th>Email</th>
                            <th>Supervision Status</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${empty allStudents}">
                                <tr>
                                    <td colspan="5">No registered students found.</td>
                                </tr>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="s" items="${allStudents}">
                                    <tr class="student-row"
                                        data-matric="<c:out value='${s.studentMatric}' />"
                                        data-name="<c:out value='${s.studentName}' />"
                                        data-status="${empty s.lecturerId ? 'AVAILABLE' : 'UNAVAILABLE'}"
                                        data-supervisor="<c:out value='${s.lecturerName}' />"
                                        onclick="selectStudent(this)">
                                        <td><c:out value="${s.studentMatric}" /></td>
                                        <td><c:out value="${s.studentName}" /></td>
                                        <td><c:out value="${s.studentEmail}" /></td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${empty s.lecturerId}">
                                                    <span class="badge badge-available">AVAILABLE</span>
                                                </c:when>
                                                <c:when test="${s.lecturerId == sessionScope.lecturerId}">
                                                    <span class="badge badge-booked">YOUR STUDENT</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge badge-booked">ALREADY ASSIGNED</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${empty s.lecturerId}">
                                                    <button type="button" class="btn btn-primary btn-sm">Select</button>
                                                </c:when>
                                                <c:otherwise>
                                                    <button type="button" class="btn btn-secondary btn-sm">Check Status</button>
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

            <!-- Availability & Assignment Preview Panel (Shown After Clicking Student) -->
            <div id="availabilityBox" class="status-preview-box">
                <h4>Selected Student Availability Details</h4>
                <p class="preview-meta">
                    <strong>Student:</strong> <span id="selName"></span> (<span id="selMatric"></span>)
                </p>
                <p class="preview-meta preview-meta-last">
                    <strong>Availability Status:</strong> <span id="selStatusBadge"></span>
                    <span id="selSupervisorInfo" class="sup-note"></span>
                </p>

                <!-- Assignment Form (Enabled only if AVAILABLE) -->
                <form id="assignForm" action="StudentController" method="post">
                    <input type="hidden" name="action" value="assign">
                    <input type="hidden" name="studentMatric" id="inputMatric">
                    <div class="form-group">
                        <label>Assign FYP Project Title</label>
                        <input type="text" name="studentFypTitle" id="inputProjectTitle" placeholder="Enter FYP Project Title for this student..." required>
                    </div>
                    <button type="submit" id="btnAssign" class="btn btn-primary">Confirm & Assign Student</button>
                </form>
            </div>
        </div>

        <!-- Edit FYP Title Card (Shown when clicking Edit on a Supervised Student) -->
        <c:if test="${not empty editSupervisee}">
            <div class="card">
                <h3>Update FYP Project Title</h3>
                <form action="StudentController" method="post">
                    <input type="hidden" name="action" value="updateTitle">
                    <input type="hidden" name="studentMatric" value="<c:out value='${editSupervisee.studentMatric}' />">
                    <div class="form-grid">
                        <div class="form-group">
                            <label>Matric ID</label>
                            <input type="text" value="<c:out value='${editSupervisee.studentMatric}' />" readonly style="background:#f3f4f6; cursor:not-allowed;">
                        </div>
                        <div class="form-group">
                            <label>Student Name</label>
                            <input type="text" value="<c:out value='${editSupervisee.studentName}' />" readonly style="background:#f3f4f6; cursor:not-allowed;">
                        </div>
                    </div>
                    <div class="form-group">
                        <label>FYP Project Title</label>
                        <input type="text" name="studentFypTitle" value="<c:out value='${editSupervisee.studentFypTitle}' />" required>
                    </div>
                    <button type="submit" class="btn btn-primary">Update Title</button>
                    <a href="StudentController?action=lecturerList" class="btn" style="margin-left:8px;">Cancel</a>
                </form>
            </div>
        </c:if>

        <!-- Existing Supervised Students List (CRUD) -->
        <div class="card">
            <h3>My Supervised Students</h3>
            <div class="table-wrap">
                <table>
                    <thead>
                        <tr>
                            <th>Matric ID</th>
                            <th>Student Name</th>
                            <th>Email</th>
                            <th>FYP Project Title</th>
                            <th>Actions (CRUD)</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${empty myStudents}">
                                <tr>
                                    <td colspan="5">You have no supervised students yet. Select an available student above to assign.</td>
                                </tr>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="ms" items="${myStudents}">
                                    <tr>
                                        <td><c:out value="${ms.studentMatric}" /></td>
                                        <td><c:out value="${ms.studentName}" /></td>
                                        <td><c:out value="${ms.studentEmail}" /></td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${not empty ms.studentFypTitle}">
                                                    <c:out value="${ms.studentFypTitle}" />
                                                </c:when>
                                                <c:otherwise>Not set yet</c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <a href="StudentController?action=editSupervisee&studentMatric=<c:out value='${ms.studentMatric}' />" class="btn btn-warning btn-sm">Edit</a>
                                            <form action="StudentController" method="post" style="display:inline;" onsubmit="return confirm('Remove this student from your supervision? Their account will remain active.');">
                                                <input type="hidden" name="action" value="remove">
                                                <input type="hidden" name="studentMatric" value="<c:out value='${ms.studentMatric}' />">
                                                <button type="submit" class="btn btn-danger btn-sm">Remove</button>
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

    <script>
        function filterStudents() {
            const input = document.getElementById("studentSearch").value.toLowerCase();
            const rows = document.querySelectorAll("#registeredStudentTable tbody tr.student-row");

            rows.forEach(row => {
                const matric = row.cells[0].textContent.toLowerCase();
                const name = row.cells[1].textContent.toLowerCase();
                row.style.display = (matric.includes(input) || name.includes(input)) ? "" : "none";
            });
        }

        function resetSearch() {
            document.getElementById("studentSearch").value = "";
            filterStudents();
        }

        function selectStudent(rowElement) {
            const matric = rowElement.dataset.matric;
            const name = rowElement.dataset.name;
            const status = rowElement.dataset.status;
            const currentSupervisor = rowElement.dataset.supervisor;

            document.querySelectorAll(".student-row").forEach(r => r.classList.remove("selected"));
            rowElement.classList.add("selected");

            const box = document.getElementById("availabilityBox");
            box.style.display = "block";

            document.getElementById("selName").textContent = name;
            document.getElementById("selMatric").textContent = matric;
            document.getElementById("inputMatric").value = matric;
            document.getElementById("inputProjectTitle").value = "";

            const badge = document.getElementById("selStatusBadge");
            const supInfo = document.getElementById("selSupervisorInfo");
            const assignForm = document.getElementById("assignForm");

            if (status === "AVAILABLE") {
                badge.className = "badge badge-available";
                badge.textContent = "AVAILABLE FOR SUPERVISION";
                supInfo.textContent = "(Not assigned to any lecturer yet)";
                assignForm.style.display = "block";
            } else {
                badge.className = "badge badge-booked";
                badge.textContent = "UNAVAILABLE";
                supInfo.textContent = "(Currently supervised by " + currentSupervisor + ")";
                assignForm.style.display = "none";
            }
        }
    </script>
</body>
</html>