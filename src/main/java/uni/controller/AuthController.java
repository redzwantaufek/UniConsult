package uni.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import uni.dao.AdminDAO;
import uni.dao.LecturerDAO;
import uni.dao.StudentDAO;
import uni.model.Admin;
import uni.model.Lecturer;
import uni.model.StudentFyp;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Servlet implementation class AuthController
 */
@WebServlet("/AuthController")
public class AuthController extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public AuthController() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null || "loginPage".equals(action)) {
            request.getRequestDispatcher("login.jsp").forward(request, response);
        } else if ("registerPage".equals(action)) {
            request.getRequestDispatcher("registration.jsp").forward(request, response);
        } else if ("logout".equals(action)) {
            logoutUser(request, response);
        } else {
            request.getRequestDispatcher("login.jsp").forward(request, response);
        }
    }

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if ("login".equals(action)) {
            loginUser(request, response);
        } else if ("register".equals(action)) {
            registerUser(request, response);
        } else {
            response.sendRedirect("AuthController?action=loginPage");
        }
    }
    
    protected void loginUser(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = trimParam(request.getParameter("email"));
        String password = request.getParameter("password");
        String role = trimParam(request.getParameter("role")).toUpperCase();

        if (email.isEmpty() || password == null || password.isEmpty()) {
            request.setAttribute("errorMsg", "Please enter your email and password.");
            request.getRequestDispatcher("login.jsp").forward(request, response);
            return;
        }

        try {
            // If role dropdown is used, check only that table; otherwise check all 3 in order
            if ("ADMIN".equals(role) || role.isEmpty()) {
                Admin admin = AdminDAO.login(email, password);
                if (admin != null) {
                    if (!"ACTIVE".equalsIgnoreCase(admin.getAccountStatus())) {
                        request.setAttribute("errorMsg", "This admin account is inactive.");
                        request.getRequestDispatcher("login.jsp").forward(request, response);
                        return;
                    }
                    HttpSession session = resetSession(request);
                    session.setAttribute("role", "ADMIN");
                    session.setAttribute("adminId", admin.getAdminId());
                    session.setAttribute("userName", admin.getStaffName());
                    response.sendRedirect("DashboardController");
                    return;
                }
            }

            if ("LECTURER".equals(role) || role.isEmpty()) {
                Lecturer lecturer = LecturerDAO.login(email, password);
                if (lecturer != null) {
                    if (!"ACTIVE".equalsIgnoreCase(lecturer.getAccountStatus())) {
                        request.setAttribute("errorMsg", "This lecturer account is inactive.");
                        request.getRequestDispatcher("login.jsp").forward(request, response);
                        return;
                    }
                    HttpSession session = resetSession(request);
                    session.setAttribute("role", "LECTURER");
                    session.setAttribute("lecturerId", lecturer.getLecturerId());
                    session.setAttribute("userName", lecturer.getLecturerName());
                    response.sendRedirect("DashboardController");
                    return;
                }
            }

            if ("STUDENT".equals(role) || role.isEmpty()) {
                StudentFyp student = StudentDAO.login(email, password);
                if (student != null) {
                    if (!"ACTIVE".equalsIgnoreCase(student.getAccountStatus())) {
                        request.setAttribute("errorMsg", "This student account is inactive.");
                        request.getRequestDispatcher("login.jsp").forward(request, response);
                        return;
                    }
                    HttpSession session = resetSession(request);
                    session.setAttribute("role", "STUDENT");
                    session.setAttribute("studentMatric", student.getStudentMatric());
                    session.setAttribute("userName", student.getStudentName());
                    response.sendRedirect("DashboardController");
                    return;
                }
            }

            request.setAttribute("errorMsg", "Invalid email, password, or selected role.");
            request.getRequestDispatcher("login.jsp").forward(request, response);

        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMsg", "Database error during login: " + e.getMessage());
            request.getRequestDispatcher("login.jsp").forward(request, response);
        }
    }

    protected void registerUser(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String role = trimParam(request.getParameter("role")).toUpperCase();
        String idValue = trimParam(request.getParameter("idValue")); // Matric No or Staff ID
        String fullName = trimParam(request.getParameter("fullName"));
        String email = trimParam(request.getParameter("email"));
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        // Block self-registering as ADMIN
        if (!"STUDENT".equals(role) && !"LECTURER".equals(role)) {
            request.setAttribute("errorMsg", "Please select Student or Lecturer.");
            request.getRequestDispatcher("registration.jsp").forward(request, response);
            return;
        }

        if (idValue.isEmpty() || fullName.isEmpty() || email.isEmpty()
                || password == null || password.isEmpty()) {
            request.setAttribute("errorMsg", "All required fields must be filled in.");
            request.getRequestDispatcher("registration.jsp").forward(request, response);
            return;
        }

        if (password.length() < 6) {
            request.setAttribute("errorMsg", "Password must be at least 6 characters.");
            request.getRequestDispatcher("registration.jsp").forward(request, response);
            return;
        }

        if (!password.equals(confirmPassword)) {
            request.setAttribute("errorMsg", "Passwords do not match.");
            request.getRequestDispatcher("registration.jsp").forward(request, response);
            return;
        }

        try {
            if ("STUDENT".equals(role)) {
                if (StudentDAO.existsByEmailOrMatric(email, idValue, "")) {
                    request.setAttribute("errorMsg", "Email or Matric Number is already registered.");
                    request.getRequestDispatcher("registration.jsp").forward(request, response);
                    return;
                }
                StudentFyp s = new StudentFyp();
                s.setStudentMatric(idValue);
                s.setStudentName(fullName);
                s.setStudentEmail(email);
                s.setStudentPassword(password);
                s.setLecturerId(null);
                s.setAccountStatus("ACTIVE");

                if (StudentDAO.addStudent(s)) {
                    request.getSession(true).setAttribute("successMsg", "Account created. Please log in.");
                    response.sendRedirect("AuthController?action=loginPage");
                } else {
                    request.setAttribute("errorMsg", "Failed to create student account.");
                    request.getRequestDispatcher("registration.jsp").forward(request, response);
                }
            } else {
                if (LecturerDAO.existsByEmailOrStaffId(email, idValue, 0)) {
                    request.setAttribute("errorMsg", "Email or Staff ID is already registered.");
                    request.getRequestDispatcher("registration.jsp").forward(request, response);
                    return;
                }
                Lecturer l = new Lecturer();
                l.setStaffId(idValue);
                l.setLecturerName(fullName);
                l.setLecturerEmail(email);
                l.setLecturerPassword(password);
                l.setAccountStatus("ACTIVE");

                if (LecturerDAO.addLecturer(l)) {
                    request.getSession(true).setAttribute("successMsg", "Account created. Please log in.");
                    response.sendRedirect("AuthController?action=loginPage");
                } else {
                    request.setAttribute("errorMsg", "Failed to create lecturer account.");
                    request.getRequestDispatcher("registration.jsp").forward(request, response);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMsg", "Database error during registration: " + e.getMessage());
            request.getRequestDispatcher("registration.jsp").forward(request, response);
        }
    }

    protected void logoutUser(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        response.sendRedirect("AuthController?action=loginPage");
    }

    private HttpSession resetSession(HttpServletRequest request) {
        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        return request.getSession(true);
    }

    private String trimParam(String value) {
        return value == null ? "" : value.trim();
    }
}