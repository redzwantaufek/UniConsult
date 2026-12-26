package uni.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;
import uni.db.DBConnection;
import uni.model.Appointment;

public class AppointmentDAO {

    // Retrieve all slots for a lecturer (optional date filter; pass null for all dates)
    public static List<Appointment> getSlotsByLecturer(int lecturerId, Date filterDate) throws SQLException {
        List<Appointment> slots = new ArrayList<>();
        String sql = filterDate == null
                ? "SELECT * FROM appointment WHERE LecturerID = ? ORDER BY Appointment_Date ASC, Appointment_StartTime ASC"
                : "SELECT * FROM appointment WHERE LecturerID = ? AND Appointment_Date = ? ORDER BY Appointment_StartTime ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, lecturerId);
            if (filterDate != null) {
                ps.setDate(2, filterDate);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    slots.add(mapSlot(rs));
                }
            }
        }
        return slots;
    }

    // Retrieve AVAILABLE upcoming slots for Student booking page
    public static List<Appointment> getAvailableSlotsByLecturer(int lecturerId, Date filterDate) throws SQLException {
        List<Appointment> slots = new ArrayList<>();
        String sql = filterDate == null
                ? "SELECT * FROM appointment WHERE LecturerID = ? AND Appointment_Status = 'AVAILABLE' "
                  + "AND Appointment_Date >= CURDATE() ORDER BY Appointment_Date ASC, Appointment_StartTime ASC"
                : "SELECT * FROM appointment WHERE LecturerID = ? AND Appointment_Status = 'AVAILABLE' "
                  + "AND Appointment_Date = ? ORDER BY Appointment_StartTime ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, lecturerId);
            if (filterDate != null) {
                ps.setDate(2, filterDate);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    slots.add(mapSlot(rs));
                }
            }
        }
        return slots;
    }

    // Retrieve one slot by ID
    public static Appointment getSlotById(int appointmentId) throws SQLException {
        String sql = "SELECT * FROM appointment WHERE AppointmentID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, appointmentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapSlot(rs);
                }
            }
        }
        return null;
    }

    // Prevent overlapping timetable slots (pass 0 for excludeId on add)
    public static boolean hasTimeOverlap(int lecturerId, Date date, Time startTime,
                                         Time endTime, int excludeId) throws SQLException {
        String sql = "SELECT 1 FROM appointment WHERE LecturerID = ? AND Appointment_Date = ? "
                   + "AND AppointmentID <> ? AND Appointment_StartTime < ? AND Appointment_EndTime > ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, lecturerId);
            ps.setDate(2, date);
            ps.setInt(3, excludeId);
            ps.setTime(4, endTime);
            ps.setTime(5, startTime);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Add a new consultation slot
    public static boolean addSlot(Appointment slot) throws SQLException {
        String sql = "INSERT INTO appointment (Appointment_Date, Appointment_StartTime, Appointment_EndTime, "
                   + "Appointment_Mode, Appointment_Status, LecturerID) VALUES (?, ?, ?, ?, 'AVAILABLE', ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, slot.getAppointmentDate());
            ps.setTime(2, slot.getAppointmentStartTime());
            ps.setTime(3, slot.getAppointmentEndTime());
            ps.setString(4, slot.getAppointmentMode());
            ps.setInt(5, slot.getLecturerId());
            return ps.executeUpdate() > 0;
        }
    }

    // Update slot (only allowed while AVAILABLE)
    public static boolean updateSlot(Appointment slot) throws SQLException {
        String sql = "UPDATE appointment SET Appointment_Date = ?, Appointment_StartTime = ?, "
                   + "Appointment_EndTime = ?, Appointment_Mode = ? "
                   + "WHERE AppointmentID = ? AND LecturerID = ? AND Appointment_Status = 'AVAILABLE'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, slot.getAppointmentDate());
            ps.setTime(2, slot.getAppointmentStartTime());
            ps.setTime(3, slot.getAppointmentEndTime());
            ps.setString(4, slot.getAppointmentMode());
            ps.setInt(5, slot.getAppointmentId());
            ps.setInt(6, slot.getLecturerId());
            return ps.executeUpdate() > 0;
        }
    }

    // Delete slot (only allowed while AVAILABLE)
    public static boolean deleteSlot(int appointmentId, int lecturerId) throws SQLException {
        String sql = "DELETE FROM appointment WHERE AppointmentID = ? AND LecturerID = ? "
                   + "AND Appointment_Status = 'AVAILABLE'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, appointmentId);
            ps.setInt(2, lecturerId);
            return ps.executeUpdate() > 0;
        }
    }

    private static Appointment mapSlot(ResultSet rs) throws SQLException {
        Appointment a = new Appointment();
        a.setAppointmentId(rs.getInt("AppointmentID"));
        a.setAppointmentDate(rs.getDate("Appointment_Date"));
        a.setAppointmentStartTime(rs.getTime("Appointment_StartTime"));
        a.setAppointmentEndTime(rs.getTime("Appointment_EndTime"));
        a.setAppointmentMode(rs.getString("Appointment_Mode"));
        a.setAppointmentStatus(rs.getString("Appointment_Status"));
        a.setLecturerId(rs.getInt("LecturerID"));
        return a;
    }
}