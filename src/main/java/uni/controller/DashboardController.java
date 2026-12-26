package uni.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import uni.dao.AdminDAO;
import uni.dao.LecturerDAO;
import uni.dao.StudentAppointmentDAO;
import uni.dao.StudentDAO;
import uni.dao.TaskDAO;
import uni.model.StudentFyp;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Servlet implementation class DashboardController
 */
@WebServlet("/DashboardController")
public class DashboardController extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public DashboardController() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setNoCache(response);
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("role") == null) {
            response.sendRedirect("AuthController?action=loginPage");
            return;
        }

        String role = (String) session.getAttribute("role");
        if ("ADMIN".equals(role)) {
            adminDashboard(request, response);
        } else if ("LECTURER".equals(role)) {
            lecturerDashboard(request, response, session);
        } else if ("STUDENT".equals(role)) {
            studentDashboard(request, response, session);
        } else {
            response.sendRedirect("AuthController?action=logout");
        }
    }
    
    protected void adminDashboard(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("totalAdmins", AdminDAO.countAdmins());
            request.setAttribute("totalLecturers", LecturerDAO.countLecturers());
            request.setAttribute("totalStudents", StudentDAO.countStudents());
            request.setAttribute("bookingCounts", StudentAppointmentDAO.countBookingsByStatus());
            request.setAttribute("recentActivity", AdminDAO.getRecentAccountActivity(5));
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMsg", "Failed to load admin dashboard: " + e.getMessage());
        }
        request.getRequestDispatcher("admin_dashboard.jsp").forward(request, response);
    }

    protected void lecturerDashboard(HttpServletRequest request, HttpServletResponse response, HttpSession session)
            throws ServletException, IOException {
        int lecturerId = (Integer) session.getAttribute("lecturerId");
        try {
            int[] bookingCounts = StudentAppointmentDAO.countBookingsByStatusForLecturer(lecturerId);
            request.setAttribute("totalStudents", StudentDAO.countStudentsByLecturer(lecturerId));
            request.setAttribute("pendingBookings", bookingCounts[0]);
            request.setAttribute("activeTasks", TaskDAO.countActiveTasksByLecturer(lecturerId));
            request.setAttribute("bookingCounts", bookingCounts);
            request.setAttribute("superviseeChart", TaskDAO.getSuperviseeTaskChartData(lecturerId));
            request.setAttribute("upcomingAppointments", StudentAppointmentDAO.getUpcomingApprovedByLecturer(lecturerId));
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMsg", "Failed to load lecturer dashboard: " + e.getMessage());
        }
        request.getRequestDispatcher("lecturer_dashboard.jsp").forward(request, response);
    }

    protected void studentDashboard(HttpServletRequest request, HttpServletResponse response, HttpSession session)
            throws ServletException, IOException {
        String studentMatric = (String) session.getAttribute("studentMatric");
        try {
            // Re-fetch from DB so supervisor assignment updates appear right away
            StudentFyp student = StudentDAO.getStudentByMatric(studentMatric);
            int[] bookingCounts = StudentAppointmentDAO.countBookingsByStatusForStudent(studentMatric);
            int[] taskCounts = TaskDAO.countTasksByStatusForStudent(studentMatric);

            request.setAttribute("student", student);
            request.setAttribute("approvedBookings", bookingCounts[1]);
            request.setAttribute("bookingCounts", bookingCounts);
            request.setAttribute("taskCounts", taskCounts);
            request.setAttribute("nextAppointment", StudentAppointmentDAO.getNextApprovedByStudent(studentMatric));
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMsg", "Failed to load student dashboard: " + e.getMessage());
        }
        request.getRequestDispatcher("student_dashboard.jsp").forward(request, response);
    }

    private void setNoCache(HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
    }

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		doGet(request, response);
	}

}
