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
import java.sql.Time;
import java.time.LocalDate;
import uni.dao.AppointmentDAO;
import uni.dao.StudentAppointmentDAO;
import uni.model.Appointment;

/**
 * Servlet implementation class AppointmentController
 */
@WebServlet("/AppointmentController")
public class AppointmentController extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public AppointmentController() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!checkRole(request, response, "LECTURER")) {
            return;
        }
        String action = request.getParameter("action");

        if (action == null || "list".equals(action)) {
            listSlotsAndBookings(request, response);
        } else if ("edit".equals(action)) {
            editSlotForm(request, response);
        } else {
            response.sendRedirect("AppointmentController?action=list");
        }
    }

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!checkRole(request, response, "LECTURER")) {
            return;
        }
        String action = request.getParameter("action");

        if ("addSlot".equals(action)) {
            addSlot(request, response);
        } else if ("updateSlot".equals(action)) {
            updateSlot(request, response);
        } else if ("deleteSlot".equals(action)) {
            deleteSlot(request, response);
        } else if ("reviewBooking".equals(action)) {
            reviewBooking(request, response);
        } else {
            response.sendRedirect("AppointmentController?action=list");
        }
    }

    // Load timetable slots (with optional date filter) and student booking requests
    protected void listSlotsAndBookings(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int lecturerId = (Integer) request.getSession().getAttribute("lecturerId");
        String filterDateParam = trimParam(request.getParameter("filterDate"));
        Date filterDate = null;

        if (!filterDateParam.isEmpty()) {
            try {
                filterDate = Date.valueOf(filterDateParam);
            } catch (IllegalArgumentException e) {
                filterDateParam = "";
                request.setAttribute("errorMsg", "Invalid filter date format.");
            }
        }

        request.setAttribute("filterDate", filterDateParam);
        request.setAttribute("todayStr", LocalDate.now().toString());
        try {
            request.setAttribute("slots", AppointmentDAO.getSlotsByLecturer(lecturerId, filterDate));
            request.setAttribute("bookings", StudentAppointmentDAO.getBookingsByLecturer(lecturerId));
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMsg", "Failed to load consultation data: " + e.getMessage());
        }
        request.getRequestDispatcher("lecturer_consultation.jsp").forward(request, response);
    }

    // Load selected AVAILABLE slot into the edit form
    protected void editSlotForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        int lecturerId = (Integer) session.getAttribute("lecturerId");
        try {
            int appointmentId = Integer.parseInt(request.getParameter("appointmentId"));
            Appointment editSlot = AppointmentDAO.getSlotById(appointmentId);
            if (editSlot == null || editSlot.getLecturerId() != lecturerId) {
                session.setAttribute("errorMsg", "Consultation slot not found.");
                response.sendRedirect("AppointmentController?action=list");
                return;
            }
            if (!"AVAILABLE".equalsIgnoreCase(editSlot.getAppointmentStatus())) {
                session.setAttribute("errorMsg", "Booked slots cannot be edited.");
                response.sendRedirect("AppointmentController?action=list");
                return;
            }
            request.setAttribute("editSlot", editSlot);
            request.setAttribute("todayStr", LocalDate.now().toString());
            request.setAttribute("slots", AppointmentDAO.getSlotsByLecturer(lecturerId, null));
            request.setAttribute("bookings", StudentAppointmentDAO.getBookingsByLecturer(lecturerId));
            request.getRequestDispatcher("lecturer_consultation.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            session.setAttribute("errorMsg", "Invalid slot ID.");
            response.sendRedirect("AppointmentController?action=list");
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("errorMsg", "Database error: " + e.getMessage());
            response.sendRedirect("AppointmentController?action=list");
        }
    }

    // Add a new AVAILABLE consultation slot
    protected void addSlot(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession();
        int lecturerId = (Integer) session.getAttribute("lecturerId");

        Date slotDate = parseDate(request.getParameter("appointmentDate"));
        Time startTime = parseTime(request.getParameter("appointmentStartTime"));
        Time endTime = parseTime(request.getParameter("appointmentEndTime"));
        String mode = normalizeMode(request.getParameter("appointmentMode"));

        if (slotDate == null || startTime == null || endTime == null || mode == null) {
            session.setAttribute("errorMsg", "Please enter a valid date, mode, start time, and end time.");
            response.sendRedirect("AppointmentController?action=list");
            return;
        }
        if (slotDate.toLocalDate().isBefore(LocalDate.now())) {
            session.setAttribute("errorMsg", "Consultation date cannot be in the past.");
            response.sendRedirect("AppointmentController?action=list");
            return;
        }
        if (!endTime.after(startTime)) {
            session.setAttribute("errorMsg", "End time must be after start time.");
            response.sendRedirect("AppointmentController?action=list");
            return;
        }

        try {
            if (AppointmentDAO.hasTimeOverlap(lecturerId, slotDate, startTime, endTime, 0)) {
                session.setAttribute("errorMsg", "This time slot overlaps with an existing slot on the same date.");
                response.sendRedirect("AppointmentController?action=list");
                return;
            }

            Appointment slot = new Appointment();
            slot.setAppointmentDate(slotDate);
            slot.setAppointmentStartTime(startTime);
            slot.setAppointmentEndTime(endTime);
            slot.setAppointmentMode(mode);
            slot.setLecturerId(lecturerId);

            if (AppointmentDAO.addSlot(slot)) {
                session.setAttribute("successMsg", "Consultation slot added.");
            } else {
                session.setAttribute("errorMsg", "Failed to add consultation slot.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("errorMsg", "Database error: " + e.getMessage());
        }
        response.sendRedirect("AppointmentController?action=list");
    }

    // Update an AVAILABLE consultation slot
    protected void updateSlot(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession();
        int lecturerId = (Integer) session.getAttribute("lecturerId");

        int appointmentId;
        try {
            appointmentId = Integer.parseInt(request.getParameter("appointmentId"));
        } catch (NumberFormatException e) {
            session.setAttribute("errorMsg", "Invalid slot ID.");
            response.sendRedirect("AppointmentController?action=list");
            return;
        }

        Date slotDate = parseDate(request.getParameter("appointmentDate"));
        Time startTime = parseTime(request.getParameter("appointmentStartTime"));
        Time endTime = parseTime(request.getParameter("appointmentEndTime"));
        String mode = normalizeMode(request.getParameter("appointmentMode"));

        if (slotDate == null || startTime == null || endTime == null || mode == null) {
            session.setAttribute("errorMsg", "Please enter a valid date, mode, start time, and end time.");
            response.sendRedirect("AppointmentController?action=edit&appointmentId=" + appointmentId);
            return;
        }
        if (slotDate.toLocalDate().isBefore(LocalDate.now())) {
            session.setAttribute("errorMsg", "Consultation date cannot be in the past.");
            response.sendRedirect("AppointmentController?action=edit&appointmentId=" + appointmentId);
            return;
        }
        if (!endTime.after(startTime)) {
            session.setAttribute("errorMsg", "End time must be after start time.");
            response.sendRedirect("AppointmentController?action=edit&appointmentId=" + appointmentId);
            return;
        }

        try {
            if (AppointmentDAO.hasTimeOverlap(lecturerId, slotDate, startTime, endTime, appointmentId)) {
                session.setAttribute("errorMsg", "Updated time overlaps with another existing slot.");
                response.sendRedirect("AppointmentController?action=edit&appointmentId=" + appointmentId);
                return;
            }

            Appointment slot = new Appointment();
            slot.setAppointmentId(appointmentId);
            slot.setAppointmentDate(slotDate);
            slot.setAppointmentStartTime(startTime);
            slot.setAppointmentEndTime(endTime);
            slot.setAppointmentMode(mode);
            slot.setLecturerId(lecturerId);

            if (AppointmentDAO.updateSlot(slot)) {
                session.setAttribute("successMsg", "Consultation slot updated.");
            } else {
                session.setAttribute("errorMsg", "Slot cannot be updated (it may already be booked or deleted).");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("errorMsg", "Database error: " + e.getMessage());
        }
        response.sendRedirect("AppointmentController?action=list");
    }

    // Delete an AVAILABLE consultation slot
    protected void deleteSlot(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession();
        int lecturerId = (Integer) session.getAttribute("lecturerId");

        try {
            int appointmentId = Integer.parseInt(request.getParameter("appointmentId"));
            if (AppointmentDAO.deleteSlot(appointmentId, lecturerId)) {
                session.setAttribute("successMsg", "Consultation slot deleted.");
            } else {
                session.setAttribute("errorMsg", "Only available slots can be deleted.");
            }
        } catch (NumberFormatException e) {
            session.setAttribute("errorMsg", "Invalid slot ID.");
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("errorMsg",
                    "Cannot delete this slot because past booking records reference it: " + e.getMessage());
        }
        response.sendRedirect("AppointmentController?action=list");
    }

    // Approve or reject a PENDING booking request (REJECTED frees the slot)
    protected void reviewBooking(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession();
        int lecturerId = (Integer) session.getAttribute("lecturerId");
        String decision = trimParam(request.getParameter("decision")).toUpperCase();
        String remark = trimParam(request.getParameter("saRemark"));

        if (!"APPROVED".equals(decision) && !"REJECTED".equals(decision)) {
            session.setAttribute("errorMsg", "Invalid approval action.");
            response.sendRedirect("AppointmentController?action=list");
            return;
        }

        try {
            int studentAppointmentId = Integer.parseInt(request.getParameter("studentAppointmentId"));
            if (StudentAppointmentDAO.reviewBooking(
                    studentAppointmentId, lecturerId, decision, remark.isEmpty() ? null : remark)) {
                session.setAttribute("successMsg",
                        "APPROVED".equals(decision)
                                ? "Booking approved."
                                : "Booking rejected and slot released back to AVAILABLE.");
            } else {
                session.setAttribute("errorMsg", "Booking could not be updated (it may no longer be PENDING).");
            }
        } catch (NumberFormatException e) {
            session.setAttribute("errorMsg", "Invalid booking ID.");
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("errorMsg", "Database error: " + e.getMessage());
        }
        response.sendRedirect("AppointmentController?action=list");
    }

    private Date parseDate(String raw) {
        String val = trimParam(raw);
        if (val.isEmpty()) {
            return null;
        }
        try {
            return Date.valueOf(val);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private Time parseTime(String raw) {
        String val = trimParam(raw);
        if (val.isEmpty()) {
            return null;
        }
        // HTML <input type="time"> sends HH:mm; java.sql.Time.valueOf requires HH:mm:ss
        if (val.length() == 5) {
            val = val + ":00";
        }
        try {
            return Time.valueOf(val);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private String normalizeMode(String raw) {
        String val = trimParam(raw);
        if ("Physical".equalsIgnoreCase(val)) {
            return "Physical";
        }
        if ("Online".equalsIgnoreCase(val)) {
            return "Online";
        }
        return null;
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