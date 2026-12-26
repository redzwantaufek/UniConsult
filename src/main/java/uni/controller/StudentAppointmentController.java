package uni.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import uni.dao.AppointmentDAO;
import uni.dao.LecturerDAO;
import uni.dao.StudentAppointmentDAO;
import uni.dao.StudentDAO;
import uni.model.Appointment;
import uni.model.Lecturer;
import uni.model.StudentAppointment;
import uni.model.StudentFyp;

/**
 * Servlet implementation class StudentAppointmentController
 */
@WebServlet("/StudentAppointmentController")
public class StudentAppointmentController extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public StudentAppointmentController() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!checkRole(request, response, "STUDENT")) {
            return;
        }
        listBookings(request, response);
    }

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!checkRole(request, response, "STUDENT")) {
            return;
        }
        String action = request.getParameter("action");

        if ("book".equals(action)) {
            bookAppointment(request, response);
        } else if ("cancel".equals(action)) {
            cancelBooking(request, response);
        } else {
            response.sendRedirect("StudentAppointmentController?action=list");
        }
    }

    // Load supervisor's upcoming AVAILABLE slots (with optional date filter) and student's own bookings
    protected void listBookings(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String studentMatric = (String) request.getSession().getAttribute("studentMatric");
        String filterDateParam = trimParam(request.getParameter("filterDate"));
        if (filterDateParam.isEmpty()) {
            filterDateParam = "ALL";
        }

        request.setAttribute("todayStr", LocalDate.now().toString());
        request.setAttribute("selectedDate", filterDateParam);

        try {
            StudentFyp student = StudentDAO.getStudentByMatric(studentMatric);
            request.setAttribute("student", student);
            request.setAttribute("bookings", StudentAppointmentDAO.getBookingsByStudent(studentMatric));

            if (student != null && student.getLecturerId() != null) {
                int lecturerId = student.getLecturerId();
                Lecturer lecturer = LecturerDAO.getLecturerById(lecturerId);
                request.setAttribute("lecturer", lecturer);

                List<Appointment> allAvailable = AppointmentDAO.getAvailableSlotsByLecturer(lecturerId, null);
                Set<Date> availableDates = new LinkedHashSet<>();
                for (Appointment slot : allAvailable) {
                    availableDates.add(slot.getAppointmentDate());
                }
                request.setAttribute("availableDates", availableDates);

                if ("ALL".equalsIgnoreCase(filterDateParam)) {
                    request.setAttribute("availableSlots", allAvailable);
                } else {
                    try {
                        Date filterDate = Date.valueOf(filterDateParam);
                        List<Appointment> filtered = new ArrayList<>();
                        for (Appointment slot : allAvailable) {
                            if (filterDate.equals(slot.getAppointmentDate())) {
                                filtered.add(slot);
                            }
                        }
                        request.setAttribute("availableSlots", filtered);
                    } catch (IllegalArgumentException e) {
                        request.setAttribute("selectedDate", "ALL");
                        request.setAttribute("availableSlots", allAvailable);
                        request.setAttribute("errorMsg", "Invalid date filter.");
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMsg", "Failed to load booking data: " + e.getMessage());
        }
        request.getRequestDispatcher("student_booking.jsp").forward(request, response);
    }

    // Book an available slot atomically under the student's assigned supervisor
    protected void bookAppointment(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession();
        String studentMatric = (String) session.getAttribute("studentMatric");
        String topic = trimParam(request.getParameter("saTopic"));

        if (topic.isEmpty()) {
            session.setAttribute("errorMsg", "Please enter a discussion topic before booking.");
            response.sendRedirect("StudentAppointmentController?action=list");
            return;
        }

        int appointmentId;
        try {
            appointmentId = Integer.parseInt(request.getParameter("appointmentId"));
        } catch (NumberFormatException e) {
            session.setAttribute("errorMsg", "Invalid consultation slot.");
            response.sendRedirect("StudentAppointmentController?action=list");
            return;
        }

        try {
            StudentFyp student = StudentDAO.getStudentByMatric(studentMatric);
            if (student == null || student.getLecturerId() == null) {
                session.setAttribute("errorMsg", "You must have an assigned supervisor before booking a slot.");
                response.sendRedirect("StudentAppointmentController?action=list");
                return;
            }

            StudentAppointment booking = new StudentAppointment();
            booking.setSaTopic(topic);
            booking.setStudentMatric(studentMatric);
            booking.setAppointmentId(appointmentId);

            if (StudentAppointmentDAO.addBooking(booking, student.getLecturerId())) {
                session.setAttribute("successMsg", "Booking request submitted (PENDING lecturer approval).");
            } else {
                session.setAttribute("errorMsg", "Slot is no longer available or does not belong to your supervisor.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("errorMsg", "Database error: " + e.getMessage());
        }
        response.sendRedirect("StudentAppointmentController?action=list");
    }

    // Cancel an upcoming PENDING or APPROVED booking and release the slot
    protected void cancelBooking(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession();
        String studentMatric = (String) session.getAttribute("studentMatric");

        try {
            int studentAppointmentId = Integer.parseInt(request.getParameter("studentAppointmentId"));
            if (StudentAppointmentDAO.cancelBooking(studentAppointmentId, studentMatric)) {
                session.setAttribute("successMsg", "Booking cancelled and slot released.");
            } else {
                session.setAttribute("errorMsg", "Only upcoming PENDING or APPROVED bookings can be cancelled.");
            }
        } catch (NumberFormatException e) {
            session.setAttribute("errorMsg", "Invalid booking ID.");
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("errorMsg", "Database error: " + e.getMessage());
        }
        response.sendRedirect("StudentAppointmentController?action=list");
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