package uni.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import uni.dao.LecturerDAO;
import uni.dao.StudentDAO;
import uni.model.Lecturer;
import uni.model.StudentFyp;

/**
 * Servlet implementation class LecturerController
 */
@WebServlet("/LecturerController")
public class LecturerController extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public LecturerController() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");

        if ("adminList".equals(action)) {
            if (!checkRole(request, response, "ADMIN")) {
                return;
            }
            listLecturer(request, response);
        } else if ("edit".equals(action)) {
            if (!checkRole(request, response, "ADMIN")) {
                return;
            }
            editFormLecturer(request, response);
        } else if ("profile".equals(action)) {
            if (!checkRole(request, response, "LECTURER")) {
                return;
            }
            showLecturerProfile(request, response);
        } else if ("studentView".equals(action)) {
            if (!checkRole(request, response, "STUDENT")) {
                return;
            }
            showAssignedLecturer(request, response);
        } else {
            response.sendRedirect("DashboardController");
        }
    }

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");

        if ("add".equals(action)) {
            if (!checkRole(request, response, "ADMIN")) {
                return;
            }
            addLecturer(request, response);
        } else if ("update".equals(action)) {
            if (!checkRole(request, response, "ADMIN")) {
                return;
            }
            updateLecturer(request, response);
        } else if ("delete".equals(action)) {
            if (!checkRole(request, response, "ADMIN")) {
                return;
            }
            deleteLecturer(request, response);
        } else if ("updateProfile".equals(action)) {
            if (!checkRole(request, response, "LECTURER")) {
                return;
            }
            updateProfile(request, response);
        } else {
            response.sendRedirect("DashboardController");
        }
    }
    
 // Admin: retrieve all lecturers
    protected void listLecturer(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("lecturers", LecturerDAO.getAllLecturers());
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMsg", "Failed to load lecturer list: " + e.getMessage());
        }
        request.getRequestDispatcher("admin_manage_lecturer.jsp").forward(request, response);
    }

    // Admin: load selected lecturer into the edit form
    protected void editFormLecturer(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            int lecturerId = Integer.parseInt(request.getParameter("lecturerId"));
            Lecturer editLecturer = LecturerDAO.getLecturerById(lecturerId);
            if (editLecturer == null) {
                request.getSession().setAttribute("errorMsg", "Lecturer record not found.");
                response.sendRedirect("LecturerController?action=adminList");
                return;
            }
            request.setAttribute("editLecturer", editLecturer);
            request.setAttribute("lecturers", LecturerDAO.getAllLecturers());
            request.getRequestDispatcher("admin_manage_lecturer.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            request.getSession().setAttribute("errorMsg", "Invalid Lecturer ID.");
            response.sendRedirect("LecturerController?action=adminList");
        } catch (SQLException e) {
            e.printStackTrace();
            request.getSession().setAttribute("errorMsg", "Database error: " + e.getMessage());
            response.sendRedirect("LecturerController?action=adminList");
        }
    }

    // Admin: add new lecturer account
    protected void addLecturer(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        String staffId = trimParam(request.getParameter("staffId"));
        String lecturerName = trimParam(request.getParameter("lecturerName"));
        String lecturerEmail = trimParam(request.getParameter("lecturerEmail"));
        String lecturerPassword = request.getParameter("lecturerPassword");
        String accountStatus = trimParam(request.getParameter("accountStatus"));

        if (staffId.isEmpty() || lecturerName.isEmpty() || lecturerEmail.isEmpty()
                || lecturerPassword == null || lecturerPassword.trim().length() < 6) {
            session.setAttribute("errorMsg", "Staff ID, Name, Email, and Password (min. 6 characters) are required.");
            response.sendRedirect("LecturerController?action=adminList");
            return;
        }

        try {
            if (LecturerDAO.existsByEmailOrStaffId(lecturerEmail, staffId, 0)) {
                session.setAttribute("errorMsg", "Staff ID or Email already exists.");
                response.sendRedirect("LecturerController?action=adminList");
                return;
            }

            Lecturer l = new Lecturer();
            l.setStaffId(staffId);
            l.setLecturerName(lecturerName);
            l.setLecturerEmail(lecturerEmail);
            l.setLecturerPassword(lecturerPassword);
            l.setAccountStatus(accountStatus.isEmpty() ? "ACTIVE" : accountStatus);

            if (LecturerDAO.addLecturer(l)) {
                session.setAttribute("successMsg", "Lecturer added successfully.");
            } else {
                session.setAttribute("errorMsg", "Failed to add lecturer.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("errorMsg", "Database error: " + e.getMessage());
        }
        response.sendRedirect("LecturerController?action=adminList");
    }

    // Admin: update lecturer account (keeps old password if blank)
    protected void updateLecturer(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        try {
            int lecturerId = Integer.parseInt(request.getParameter("lecturerId"));
            String staffId = trimParam(request.getParameter("staffId"));
            String lecturerName = trimParam(request.getParameter("lecturerName"));
            String lecturerEmail = trimParam(request.getParameter("lecturerEmail"));
            String lecturerPassword = request.getParameter("lecturerPassword");
            String accountStatus = trimParam(request.getParameter("accountStatus"));

            if (staffId.isEmpty() || lecturerName.isEmpty() || lecturerEmail.isEmpty()) {
                session.setAttribute("errorMsg", "Staff ID, Name, and Email are required.");
                response.sendRedirect("LecturerController?action=adminList");
                return;
            }

            if (lecturerPassword != null && !lecturerPassword.isBlank() && lecturerPassword.trim().length() < 6) {
                session.setAttribute("errorMsg", "New password must be at least 6 characters.");
                response.sendRedirect("LecturerController?action=edit&lecturerId=" + lecturerId);
                return;
            }

            if (LecturerDAO.existsByEmailOrStaffId(lecturerEmail, staffId, lecturerId)) {
                session.setAttribute("errorMsg", "Staff ID or Email already belongs to another lecturer.");
                response.sendRedirect("LecturerController?action=edit&lecturerId=" + lecturerId);
                return;
            }

            Lecturer l = new Lecturer();
            l.setLecturerId(lecturerId);
            l.setStaffId(staffId);
            l.setLecturerName(lecturerName);
            l.setLecturerEmail(lecturerEmail);
            l.setLecturerPassword(lecturerPassword);
            l.setAccountStatus(accountStatus.isEmpty() ? "ACTIVE" : accountStatus);

            if (LecturerDAO.updateLecturer(l)) {
                session.setAttribute("successMsg", "Lecturer updated successfully.");
            } else {
                session.setAttribute("errorMsg", "Lecturer record not found.");
            }
        } catch (NumberFormatException e) {
            session.setAttribute("errorMsg", "Invalid Lecturer ID.");
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("errorMsg", "Database error: " + e.getMessage());
        }
        response.sendRedirect("LecturerController?action=adminList");
    }

    // Admin: delete lecturer account
    protected void deleteLecturer(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        try {
            int lecturerId = Integer.parseInt(request.getParameter("lecturerId"));
            if (LecturerDAO.deleteLecturer(lecturerId)) {
                session.setAttribute("successMsg", "Lecturer deleted successfully.");
            } else {
                session.setAttribute("errorMsg", "Lecturer record not found.");
            }
        } catch (NumberFormatException e) {
            session.setAttribute("errorMsg", "Invalid Lecturer ID.");
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("errorMsg", "Cannot delete lecturer (existing consultation slots may reference this account): " + e.getMessage());
        }
        response.sendRedirect("LecturerController?action=adminList");
    }

    // Lecturer: display own contact & office information
    protected void showLecturerProfile(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int lecturerId = (Integer) request.getSession().getAttribute("lecturerId");
        try {
            request.setAttribute("lecturer", LecturerDAO.getLecturerById(lecturerId));
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMsg", "Failed to load profile: " + e.getMessage());
        }
        request.getRequestDispatcher("lecturer_information.jsp").forward(request, response);
    }

    // Lecturer: update own name, phone, office room, and meeting link
    protected void updateProfile(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        int lecturerId = (Integer) session.getAttribute("lecturerId");

        String name = trimParam(request.getParameter("lecturerName"));
        String phoneNum = trimParam(request.getParameter("lecturerPhoneNum"));
        String officeNum = trimParam(request.getParameter("lecturerOfficeNum"));
        String meetingLink = trimParam(request.getParameter("lecturerMeetingLink"));

        if (name.isEmpty()) {
            session.setAttribute("errorMsg", "Full Name cannot be empty.");
            response.sendRedirect("LecturerController?action=profile");
            return;
        }

        if (!meetingLink.isEmpty() && !meetingLink.startsWith("http://") && !meetingLink.startsWith("https://")) {
            session.setAttribute("errorMsg", "Online consultation link must start with http:// or https://.");
            response.sendRedirect("LecturerController?action=profile");
            return;
        }

        try {
            if (LecturerDAO.updateLecturerInfo(lecturerId, name, phoneNum, officeNum, meetingLink)) {
                session.setAttribute("userName", name);
                session.setAttribute("successMsg", "Information updated successfully.");
            } else {
                session.setAttribute("errorMsg", "Failed to update information.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("errorMsg", "Database error: " + e.getMessage());
        }
        response.sendRedirect("LecturerController?action=profile");
    }

    // Student: view assigned supervisor contact details
    protected void showAssignedLecturer(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String studentMatric = (String) request.getSession().getAttribute("studentMatric");
        try {
            StudentFyp student = StudentDAO.getStudentByMatric(studentMatric);
            request.setAttribute("student", student);
            if (student != null && student.getLecturerId() != null) {
                Lecturer lecturer = LecturerDAO.getLecturerById(student.getLecturerId());
                request.setAttribute("lecturer", lecturer);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMsg", "Failed to load supervisor information: " + e.getMessage());
        }
        request.getRequestDispatcher("student_lecturer_info.jsp").forward(request, response);
    }

    private boolean checkRole(HttpServletRequest request, HttpServletResponse response, String expectedRole)
            throws IOException {
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        HttpSession session = request.getSession(false);
        if (session == null || !expectedRole.equals(session.getAttribute("role"))) {
            response.sendRedirect("AuthController?action=loginPage");
            return false;
        }
        return true;
    }

    private String trimParam(String value) {
        return value == null ? "" : value.trim();
    }
}
