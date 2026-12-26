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
    <title>UniConsult - Manage Lecturer</title>
    <link rel="stylesheet" href="style.css">
    <link rel="icon" type="image/jpeg" href="${pageContext.request.contextPath}/images/UniConsult_Logo_5.jpeg">
</head>
<body>
    <div class="navbar">
        <a href="DashboardController" class="brand"> <img src="${pageContext.request.contextPath}/images/UniConsult_Logo_5.jpeg" 
		alt="UniConsult" class="nav-logo"> <span>UniConsult | Admin</span> 
		</a>
        <div class="nav-links">
            <a href="DashboardController">Dashboard</a>
            <a href="LecturerController?action=adminList" class="active">Manage Lecturer</a>
            <a href="StudentController?action=adminList">Manage Student</a>
            <a href="AdminController?action=list">Manage Admin</a>
            <a href="AuthController?action=logout">Logout</a>
        </div>
    </div>

    <div class="container">
        <div class="page-header">
            <h2>Manage Lecturer Account</h2>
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
            <c:choose>
                <c:when test="${not empty editLecturer}">
                    <h3>Update Lecturer</h3>
                </c:when>
                <c:otherwise>
                    <h3>Add New Lecturer</h3>
                </c:otherwise>
            </c:choose>

            <form action="LecturerController" method="post">
                <c:choose>
                    <c:when test="${not empty editLecturer}">
                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="lecturerId" value="${editLecturer.lecturerId}">
                    </c:when>
                    <c:otherwise>
                        <input type="hidden" name="action" value="add">
                    </c:otherwise>
                </c:choose>

                <div class="form-grid">
                    <div class="form-group">
                        <label>Staff ID</label>
                        <input type="text" name="staffId" value="<c:out value='${editLecturer.staffId}' />" placeholder="e.g. STF1042" required>
                    </div>
                    <div class="form-group">
                        <label>Full Name</label>
                        <input type="text" name="lecturerName" value="<c:out value='${editLecturer.lecturerName}' />" placeholder="e.g. Ts. Dr. Ahmad Bin Kassim" required>
                    </div>
                    <div class="form-group">
                        <label>Email</label>
                        <input type="email" name="lecturerEmail" value="<c:out value='${editLecturer.lecturerEmail}' />" placeholder="e.g. ahmadkassim@uitm.edu.my" required>
                    </div>
                    <div class="form-group">
                        <label>Password</label>
                        <c:choose>
                            <c:when test="${not empty editLecturer}">
                                <input type="password" name="lecturerPassword" minlength="6" placeholder="Leave blank to keep current password">
                            </c:when>
                            <c:otherwise>
                                <input type="password" name="lecturerPassword" minlength="6" placeholder="Enter password (min. 6 characters)" required>
                            </c:otherwise>
                        </c:choose>
                    </div>
                    <div class="form-group">
                        <label>Account Status</label>
                        <select name="accountStatus" required>
                            <c:choose>
                                <c:when test="${editLecturer.accountStatus == 'INACTIVE'}">
                                    <option value="ACTIVE">ACTIVE</option>
                                    <option value="INACTIVE" selected>INACTIVE</option>
                                </c:when>
                                <c:otherwise>
                                    <option value="ACTIVE" selected>ACTIVE</option>
                                    <option value="INACTIVE">INACTIVE</option>
                                </c:otherwise>
                            </c:choose>
                        </select>
                    </div>
                </div>

                <c:choose>
                    <c:when test="${not empty editLecturer}">
                        <button type="submit" class="btn btn-primary">Update Lecturer</button>
                        <a href="LecturerController?action=adminList" class="btn" style="margin-left:8px;">Cancel</a>
                    </c:when>
                    <c:otherwise>
                        <button type="submit" class="btn btn-primary">Save Lecturer</button>
                    </c:otherwise>
                </c:choose>
            </form>
        </div>

        <div class="card">
            <h3>Lecturer Accounts List</h3>
            <div class="table-wrap">
                <table>
                    <thead>
                        <tr>
                            <th>Staff ID</th>
                            <th>Full Name</th>
                            <th>Email</th>
                            <th>Status</th>
                            <th>Actions (CRUD)</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${empty lecturers}">
                                <tr>
                                    <td colspan="5">No lecturer accounts found.</td>
                                </tr>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="l" items="${lecturers}">
                                    <tr>
                                        <td><c:out value="${l.staffId}" /></td>
                                        <td><c:out value="${l.lecturerName}" /></td>
                                        <td><c:out value="${l.lecturerEmail}" /></td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${l.accountStatus == 'ACTIVE'}">
                                                    <span class="badge badge-approved">ACTIVE</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge" style="background:#fce8e6; color:#a50e0e;"><c:out value="${l.accountStatus}" /></span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <a href="LecturerController?action=edit&lecturerId=${l.lecturerId}" class="btn btn-warning btn-sm">Edit</a>
                                            <form action="LecturerController" method="post" style="display:inline;" onsubmit="return confirm('Delete this lecturer account?');">
                                                <input type="hidden" name="action" value="delete">
                                                <input type="hidden" name="lecturerId" value="${l.lecturerId}">
                                                <button type="submit" class="btn btn-danger btn-sm">Delete</button>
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