package uni.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import uni.db.DBConnection;
import uni.model.StudentAppointment;

public class StudentAppointmentDAO {

    // Create a booking and lock the slot atomically (prevents double-booking)
    public static boolean addBooking(StudentAppointment booking, int assignedLecturerId) throws SQLException {
        String lockSql = "UPDATE appointment SET Appointment_Status = 'BOOKED' "
                       + "WHERE AppointmentID = ? AND LecturerID = ? AND Appointment_Status = 'AVAILABLE'";
        String insertSql = "INSERT INTO student_appointment (SA_Topic, SA_Booking_Status, StudentMatric, AppointmentID) "
                         + "VALUES (?, 'PENDING', ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement lockPs = conn.prepareStatement(lockSql)) {
                    lockPs.setInt(1, booking.getAppointmentId());
                    lockPs.setInt(2, assignedLecturerId);
                    if (lockPs.executeUpdate() == 0) {
                        conn.rollback();
                        return false;
                    }
                }
                try (PreparedStatement insPs = conn.prepareStatement(insertSql)) {
                    insPs.setString(1, booking.getSaTopic());
                    insPs.setString(2, booking.getStudentMatric());
                    insPs.setInt(3, booking.getAppointmentId());
                    insPs.executeUpdate();
                }
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // Lecturer approves or rejects PENDING booking with remark (REJECTED frees slot)
    public static boolean reviewBooking(int studentAppointmentId, int lecturerId,
                                        String decision, String remark) throws SQLException {
        String status = decision == null ? "" : decision.trim().toUpperCase();
        if (!"APPROVED".equals(status) && !"REJECTED".equals(status)) {
            return false;
        }

        String findSql = "SELECT sa.AppointmentID FROM student_appointment sa "
                       + "INNER JOIN appointment a ON sa.AppointmentID = a.AppointmentID "
                       + "WHERE sa.StudentAppointmentID = ? AND a.LecturerID = ? "
                       + "AND sa.SA_Booking_Status = 'PENDING' FOR UPDATE";
        String updateBookingSql = "UPDATE student_appointment SET SA_Booking_Status = ?, SA_Remark = ? "
                                + "WHERE StudentAppointmentID = ?";
        String releaseSlotSql = "UPDATE appointment SET Appointment_Status = 'AVAILABLE' WHERE AppointmentID = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int appointmentId;
                try (PreparedStatement findPs = conn.prepareStatement(findSql)) {
                    findPs.setInt(1, studentAppointmentId);
                    findPs.setInt(2, lecturerId);
                    try (ResultSet rs = findPs.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }
                        appointmentId = rs.getInt("AppointmentID");
                    }
                }
                try (PreparedStatement updPs = conn.prepareStatement(updateBookingSql)) {
                    updPs.setString(1, status);
                    updPs.setString(2, remark);
                    updPs.setInt(3, studentAppointmentId);
                    updPs.executeUpdate();
                }
                if ("REJECTED".equals(status)) {
                    try (PreparedStatement relPs = conn.prepareStatement(releaseSlotSql)) {
                        relPs.setInt(1, appointmentId);
                        relPs.executeUpdate();
                    }
                }
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // Student cancels an upcoming PENDING or APPROVED booking and frees the slot
    public static boolean cancelBooking(int studentAppointmentId, String studentMatric) throws SQLException {
        String findSql = "SELECT sa.AppointmentID FROM student_appointment sa "
                       + "INNER JOIN appointment a ON sa.AppointmentID = a.AppointmentID "
                       + "WHERE sa.StudentAppointmentID = ? AND sa.StudentMatric = ? "
                       + "AND sa.SA_Booking_Status IN ('PENDING', 'APPROVED') "
                       + "AND a.Appointment_Date >= CURDATE() FOR UPDATE";
        String cancelSql = "UPDATE student_appointment SET SA_Booking_Status = 'CANCELLED' "
                         + "WHERE StudentAppointmentID = ?";
        String releaseSlotSql = "UPDATE appointment SET Appointment_Status = 'AVAILABLE' WHERE AppointmentID = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int appointmentId;
                try (PreparedStatement findPs = conn.prepareStatement(findSql)) {
                    findPs.setInt(1, studentAppointmentId);
                    findPs.setString(2, studentMatric);
                    try (ResultSet rs = findPs.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }
                        appointmentId = rs.getInt("AppointmentID");
                    }
                }
                try (PreparedStatement cPs = conn.prepareStatement(cancelSql)) {
                    cPs.setInt(1, studentAppointmentId);
                    cPs.executeUpdate();
                }
                try (PreparedStatement relPs = conn.prepareStatement(releaseSlotSql)) {
                    relPs.setInt(1, appointmentId);
                    relPs.executeUpdate();
                }
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // Retrieve all bookings for a student
    public static List<StudentAppointment> getBookingsByStudent(String studentMatric) throws SQLException {
        List<StudentAppointment> bookings = new ArrayList<>();
        String sql = baseJoinSql()
                   + "WHERE sa.StudentMatric = ? "
                   + "ORDER BY a.Appointment_Date DESC, a.Appointment_StartTime DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, studentMatric);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapBooking(rs));
                }
            }
        }
        return bookings;
    }

    // Retrieve all booking requests for a lecturer
    public static List<StudentAppointment> getBookingsByLecturer(int lecturerId) throws SQLException {
        List<StudentAppointment> bookings = new ArrayList<>();
        String sql = baseJoinSql()
                   + "WHERE a.LecturerID = ? "
                   + "ORDER BY a.Appointment_Date DESC, a.Appointment_StartTime DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, lecturerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapBooking(rs));
                }
            }
        }
        return bookings;
    }

    // Retrieve upcoming APPROVED consultations for Lecturer dashboard
    public static List<StudentAppointment> getUpcomingApprovedByLecturer(int lecturerId) throws SQLException {
        List<StudentAppointment> bookings = new ArrayList<>();
        String sql = baseJoinSql()
                   + "WHERE a.LecturerID = ? AND sa.SA_Booking_Status = 'APPROVED' "
                   + "AND a.Appointment_Date >= CURDATE() "
                   + "ORDER BY a.Appointment_Date ASC, a.Appointment_StartTime ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, lecturerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapBooking(rs));
                }
            }
        }
        return bookings;
    }

    // Retrieve next APPROVED consultation for Student dashboard
    public static StudentAppointment getNextApprovedByStudent(String studentMatric) throws SQLException {
        String sql = baseJoinSql()
                   + "WHERE sa.StudentMatric = ? AND sa.SA_Booking_Status = 'APPROVED' "
                   + "AND a.Appointment_Date >= CURDATE() "
                   + "ORDER BY a.Appointment_Date ASC, a.Appointment_StartTime ASC LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, studentMatric);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapBooking(rs);
                }
            }
        }
        return null;
    }

    // Returns [0]=PENDING, [1]=APPROVED, [2]=REJECTED, [3]=CANCELLED
    public static int[] countBookingsByStatus() throws SQLException {
        String sql = "SELECT SA_Booking_Status, COUNT(*) FROM student_appointment GROUP BY SA_Booking_Status";
        return loadBookingCounts(sql, null);
    }

    // Returns [0]=PENDING, [1]=APPROVED, [2]=REJECTED, [3]=CANCELLED
    public static int[] countBookingsByStatusForLecturer(int lecturerId) throws SQLException {
        String sql = "SELECT sa.SA_Booking_Status, COUNT(*) FROM student_appointment sa "
                   + "INNER JOIN appointment a ON sa.AppointmentID = a.AppointmentID "
                   + "WHERE a.LecturerID = ? GROUP BY sa.SA_Booking_Status";
        return loadBookingCounts(sql, lecturerId);
    }

    // Returns [0]=PENDING, [1]=APPROVED, [2]=REJECTED, [3]=CANCELLED
    public static int[] countBookingsByStatusForStudent(String studentMatric) throws SQLException {
        String sql = "SELECT SA_Booking_Status, COUNT(*) FROM student_appointment "
                   + "WHERE StudentMatric = ? GROUP BY SA_Booking_Status";
        return loadBookingCounts(sql, studentMatric);
    }

    private static int[] loadBookingCounts(String sql, Object param) throws SQLException {
        int[] counts = new int[4];
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (param instanceof Integer) {
                ps.setInt(1, (Integer) param);
            } else if (param instanceof String) {
                ps.setString(1, (String) param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String status = rs.getString(1);
                    int cnt = rs.getInt(2);
                    if (status == null) {
                        continue;
                    }
                    switch (status.toUpperCase()) {
                        case "PENDING":   counts[0] = cnt; break;
                        case "APPROVED":  counts[1] = cnt; break;
                        case "REJECTED":  counts[2] = cnt; break;
                        case "CANCELLED": counts[3] = cnt; break;
                        default: break;
                    }
                }
            }
        }
        return counts;
    }

    private static String baseJoinSql() {
        return "SELECT sa.StudentAppointmentID, sa.SA_Topic, sa.SA_Booking_Status, sa.SA_Remark, "
             + "sa.StudentMatric, sa.AppointmentID, sa.Created_At, "
             + "s.Student_Name, l.Lecturer_Name, "
             + "a.Appointment_Date, a.Appointment_StartTime, a.Appointment_EndTime, a.Appointment_Mode "
             + "FROM student_appointment sa "
             + "INNER JOIN appointment a ON sa.AppointmentID = a.AppointmentID "
             + "INNER JOIN student_fyp s ON sa.StudentMatric = s.StudentMatric "
             + "INNER JOIN lecturer l ON a.LecturerID = l.LecturerID ";
    }

    private static StudentAppointment mapBooking(ResultSet rs) throws SQLException {
        StudentAppointment b = new StudentAppointment();
        b.setStudentAppointmentId(rs.getInt("StudentAppointmentID"));
        b.setSaTopic(rs.getString("SA_Topic"));
        b.setSaBookingStatus(rs.getString("SA_Booking_Status"));
        b.setSaRemark(rs.getString("SA_Remark"));
        b.setStudentMatric(rs.getString("StudentMatric"));
        b.setAppointmentId(rs.getInt("AppointmentID"));
        b.setCreatedAt(rs.getTimestamp("Created_At"));
        b.setStudentName(rs.getString("Student_Name"));
        b.setLecturerName(rs.getString("Lecturer_Name"));
        b.setAppointmentDate(rs.getDate("Appointment_Date"));
        b.setAppointmentStartTime(rs.getTime("Appointment_StartTime"));
        b.setAppointmentEndTime(rs.getTime("Appointment_EndTime"));
        b.setAppointmentMode(rs.getString("Appointment_Mode"));
        return b;
    }
}