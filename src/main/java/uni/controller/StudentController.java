package uni.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import uni.dao.StudentDAO;
import uni.model.StudentFyp;

/**
 * Servlet implementation class StudentController
 */
@WebServlet("/StudentController")
public class StudentController extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public StudentController() {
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
            listStudentsAdmin(request, response);
        } else if ("edit".equals(action)) {
            if (!checkRole(request, response, "ADMIN")) {
                return;
            }
            editFormStudentAdmin(request, response);
        } else if ("lecturerList".equals(action)) {
            if (!checkRole(request, response, "LECTURER")) {
                return;
            }
            listStudentsLecturer(request, response);
        } else if ("editSupervisee".equals(action)) {
            if (!checkRole(request, response, "LECTURER")) {
                return;
            }
            editFormSupervisee(request, response);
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
            addStudent(request, response);
        } else if ("update".equals(action)) {
            if (!checkRole(request, response, "ADMIN")) {
                return;
            }
            updateStudent(request, response);
        } else if ("delete".equals(action)) {
            if (!checkRole(request, response, "ADMIN")) {
                return;
            }
            deleteStudent(request, response);
        } else if ("assign".equals(action)) {
            if (!checkRole(request, response, "LECTURER")) {
                return;
            }
            assignStudent(request, response);
        } else if ("updateTitle".equals(action)) {
            if (!checkRole(request, response, "LECTURER")) {
                return;
            }
            updateSuperviseeTitle(request, response);
        } else if ("remove".equals(action)) {
            if (!checkRole(request, response, "LECTURER")) {
                return;
            }
            removeStudent(request, response);
        } else {
            response.sendRedirect("DashboardController");
        }
    }

    // Admin: retrieve all students
    protected void listStudentsAdmin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("students", StudentDAO.getAllStudents());
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMsg", "Failed to load student list: " + e.getMessage());
        }
        request.getRequestDispatcher("admin_manage_student.jsp").forward(request, response);
    }

    // Admin: load selected student into edit form
    protected void editFormStudentAdmin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String studentMatric = trimParam(request.getParameter("studentMatric"));
        try {
            StudentFyp editStudent = StudentDAO.getStudentByMatric(studentMatric);
            if (editStudent == null) {
                request.getSession().setAttribute("errorMsg", "Student record not found.");
                response.sendRedirect("StudentController?action=adminList");
                return;
            }
            request.setAttribute("editStudent", editStudent);
            request.setAttribute("students", StudentDAO.getAllStudents());
            request.getRequestDispatcher("admin_manage_student.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            request.getSession().setAttribute("errorMsg", "Database error: " + e.getMessage());
            response.sendRedirect("StudentController?action=adminList");
        }
    }

    // Admin: add new student account
    protected void addStudent(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        String studentMatric = trimParam(request.getParameter("studentMatric"));
        String studentName = trimParam(request.getParameter("studentName"));
        String studentEmail = trimParam(request.getParameter("studentEmail"));
        String studentPassword = request.getParameter("studentPassword");
        String accountStatus = trimParam(request.getParameter("accountStatus"));

        if (studentMatric.isEmpty() || studentName.isEmpty() || studentEmail.isEmpty()
                || studentPassword == null || studentPassword.trim().length() < 6) {
            session.setAttribute("errorMsg", "Matric ID, Name, Email, and Password (min. 6 characters) are required.");
            response.sendRedirect("StudentController?action=adminList");
            return;
        }

        try {
            if (StudentDAO.existsByEmailOrMatric(studentEmail, studentMatric, "")) {
                session.setAttribute("errorMsg", "Matric ID or Email already exists.");
                response.sendRedirect("StudentController?action=adminList");
                return;
            }

            StudentFyp s = new StudentFyp();
            s.setStudentMatric(studentMatric);
            s.setStudentName(studentName);
            s.setStudentEmail(studentEmail);
            s.setStudentPassword(studentPassword);
            s.setLecturerId(null);
            s.setStudentFypTitle(null);
            s.setAccountStatus(accountStatus.isEmpty() ? "ACTIVE" : accountStatus);

            if (StudentDAO.addStudent(s)) {
                session.setAttribute("successMsg", "Student added successfully.");
            } else {
                session.setAttribute("errorMsg", "Failed to add student.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("errorMsg", "Database error: " + e.getMessage());
        }
        response.sendRedirect("StudentController?action=adminList");
    }

    // Admin: update student account (keeps old password if blank)
    protected void updateStudent(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        String studentMatric = trimParam(request.getParameter("studentMatric"));
        String studentName = trimParam(request.getParameter("studentName"));
        String studentEmail = trimParam(request.getParameter("studentEmail"));
        String studentPassword = request.getParameter("studentPassword");
        String accountStatus = trimParam(request.getParameter("accountStatus"));

        if (studentMatric.isEmpty() || studentName.isEmpty() || studentEmail.isEmpty()) {
            session.setAttribute("errorMsg", "Matric ID, Name, and Email are required.");
            response.sendRedirect("StudentController?action=adminList");
            return;
        }

        String encodedMatric = URLEncoder.encode(studentMatric, StandardCharsets.UTF_8);

        if (studentPassword != null && !studentPassword.isBlank() && studentPassword.trim().length() < 6) {
            session.setAttribute("errorMsg", "New password must be at least 6 characters.");
            response.sendRedirect("StudentController?action=edit&studentMatric=" + encodedMatric);
            return;
        }

        try {
            if (StudentDAO.existsByEmailOrMatric(studentEmail, studentMatric, studentMatric)) {
                session.setAttribute("errorMsg", "Email already belongs to another student.");
                response.sendRedirect("StudentController?action=edit&studentMatric=" + encodedMatric);
                return;
            }

            StudentFyp s = new StudentFyp();
            s.setStudentMatric(studentMatric);
            s.setStudentName(studentName);
            s.setStudentEmail(studentEmail);
            s.setStudentPassword(studentPassword);
            s.setAccountStatus(accountStatus.isEmpty() ? "ACTIVE" : accountStatus);

            if (StudentDAO.updateStudent(s)) {
                session.setAttribute("successMsg", "Student updated successfully.");
            } else {
                session.setAttribute("errorMsg", "Student record not found.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("errorMsg", "Database error: " + e.getMessage());
        }
        response.sendRedirect("StudentController?action=adminList");
    }

    // Admin: delete student account
    protected void deleteStudent(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        String studentMatric = trimParam(request.getParameter("studentMatric"));

        if (studentMatric.isEmpty()) {
            session.setAttribute("errorMsg", "Invalid Matric ID.");
            response.sendRedirect("StudentController?action=adminList");
            return;
        }

        try {
            if (StudentDAO.deleteStudent(studentMatric)) {
                session.setAttribute("successMsg", "Student deleted successfully.");
            } else {
                session.setAttribute("errorMsg", "Student record not found.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("errorMsg", "Cannot delete student (existing bookings or tasks may reference this account): " + e.getMessage());
        }
        response.sendRedirect("StudentController?action=adminList");
    }

    // Lecturer: load registered student directory and own supervised students
    protected void listStudentsLecturer(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int lecturerId = (Integer) request.getSession().getAttribute("lecturerId");
        String keyword = trimParam(request.getParameter("keyword"));
        try {
            request.setAttribute("keyword", keyword);
            request.setAttribute("allStudents",
                    keyword.isEmpty() ? StudentDAO.getAllStudents() : StudentDAO.searchStudents(keyword));
            request.setAttribute("myStudents", StudentDAO.getStudentsByLecturer(lecturerId));
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMsg", "Failed to load students: " + e.getMessage());
        }
        request.getRequestDispatcher("lecturer_manage_student.jsp").forward(request, response);
    }

    // Lecturer: load edit form for own supervisee's FYP title
    protected void editFormSupervisee(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        int lecturerId = (Integer) session.getAttribute("lecturerId");
        String studentMatric = trimParam(request.getParameter("studentMatric"));
        try {
            StudentFyp target = StudentDAO.getStudentByMatric(studentMatric);
            if (target == null || !Integer.valueOf(lecturerId).equals(target.getLecturerId())) {
                session.setAttribute("errorMsg", "You can only edit students under your supervision.");
                response.sendRedirect("StudentController?action=lecturerList");
                return;
            }
            request.setAttribute("editSupervisee", target);
            request.setAttribute("allStudents", StudentDAO.getAllStudents());
            request.setAttribute("myStudents", StudentDAO.getStudentsByLecturer(lecturerId));
            request.getRequestDispatcher("lecturer_manage_student.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("errorMsg", "Database error: " + e.getMessage());
            response.sendRedirect("StudentController?action=lecturerList");
        }
    }

    // Lecturer: claim an unassigned student and set their FYP title
    protected void assignStudent(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        int lecturerId = (Integer) session.getAttribute("lecturerId");
        String studentMatric = trimParam(request.getParameter("studentMatric"));
        String fypTitle = trimParam(request.getParameter("studentFypTitle"));

        if (studentMatric.isEmpty() || fypTitle.isEmpty()) {
            session.setAttribute("errorMsg", "Please select a student and enter the FYP Project Title.");
            response.sendRedirect("StudentController?action=lecturerList");
            return;
        }

        try {
            if (StudentDAO.assignSupervisor(studentMatric, lecturerId, fypTitle)) {
                session.setAttribute("successMsg", "Student (" + studentMatric + ") assigned to your supervision.");
            } else {
                session.setAttribute("errorMsg", "Student is already assigned to a supervisor or does not exist.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("errorMsg", "Database error: " + e.getMessage());
        }
        response.sendRedirect("StudentController?action=lecturerList");
    }

    // Lecturer: update FYP title for an existing supervisee
    protected void updateSuperviseeTitle(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        int lecturerId = (Integer) session.getAttribute("lecturerId");
        String studentMatric = trimParam(request.getParameter("studentMatric"));
        String fypTitle = trimParam(request.getParameter("studentFypTitle"));

        if (studentMatric.isEmpty() || fypTitle.isEmpty()) {
            session.setAttribute("errorMsg", "FYP Project Title cannot be empty.");
            response.sendRedirect("StudentController?action=lecturerList");
            return;
        }

        try {
            if (StudentDAO.updateSuperviseeTitle(studentMatric, lecturerId, fypTitle)) {
                session.setAttribute("successMsg", "FYP Project Title updated.");
            } else {
                session.setAttribute("errorMsg", "Failed to update title (student is not under your supervision).");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("errorMsg", "Database error: " + e.getMessage());
        }
        response.sendRedirect("StudentController?action=lecturerList");
    }

    // Lecturer: unassign a supervisee (sets LecturerID back to NULL)
    protected void removeStudent(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        int lecturerId = (Integer) session.getAttribute("lecturerId");
        String studentMatric = trimParam(request.getParameter("studentMatric"));

        if (studentMatric.isEmpty()) {
            session.setAttribute("errorMsg", "Invalid Matric ID.");
            response.sendRedirect("StudentController?action=lecturerList");
            return;
        }

        try {
            if (StudentDAO.removeSupervisor(studentMatric, lecturerId)) {
                session.setAttribute("successMsg", "Student (" + studentMatric + ") removed from your supervision.");
            } else {
                session.setAttribute("errorMsg", "Student record not found under your supervision.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("errorMsg", "Database error: " + e.getMessage());
        }
        response.sendRedirect("StudentController?action=lecturerList");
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