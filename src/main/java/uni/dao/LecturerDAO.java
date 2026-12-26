package uni.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import uni.db.DBConnection;
import uni.db.PasswordUtil;
import uni.model.Lecturer;

public class LecturerDAO {

    // Verify lecturer login
    public static Lecturer login(String email, String plainPassword) throws SQLException {
        String sql = "SELECT LecturerID, Lecturer_Name, Staff_ID, Lecturer_Email, Lecturer_Password, "
                   + "Lecturer_PhoneNum, Lecturer_OfficeNum, Lecturer_MeetingLink, Account_Status, Created_At "
                   + "FROM lecturer WHERE Lecturer_Email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("Lecturer_Password");
                    if (PasswordUtil.verifyPassword(plainPassword, storedHash)) {
                        Lecturer l = mapLecturer(rs);
                        l.setLecturerPassword(null);
                        return l;
                    }
                }
            }
        }
        return null;
    }

    // Retrieve all lecturers
    public static List<Lecturer> getAllLecturers() throws SQLException {
        List<Lecturer> lecturers = new ArrayList<>();
        String sql = "SELECT LecturerID, Lecturer_Name, Staff_ID, Lecturer_Email, Lecturer_PhoneNum, "
                   + "Lecturer_OfficeNum, Lecturer_MeetingLink, Account_Status, Created_At "
                   + "FROM lecturer ORDER BY LecturerID ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lecturers.add(mapLecturer(rs));
            }
        }
        return lecturers;
    }

    // Retrieve one lecturer by ID
    public static Lecturer getLecturerById(int lecturerId) throws SQLException {
        String sql = "SELECT LecturerID, Lecturer_Name, Staff_ID, Lecturer_Email, Lecturer_PhoneNum, "
                   + "Lecturer_OfficeNum, Lecturer_MeetingLink, Account_Status, Created_At "
                   + "FROM lecturer WHERE LecturerID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, lecturerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapLecturer(rs);
                }
            }
        }
        return null;
    }

    // Check duplicate email or Staff_ID (pass 0 for excludeLecturerId on add)
    public static boolean existsByEmailOrStaffId(String email, String staffId, int excludeLecturerId) throws SQLException {
        String sql = "SELECT 1 FROM lecturer WHERE (Lecturer_Email = ? OR Staff_ID = ?) AND LecturerID <> ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, staffId);
            ps.setInt(3, excludeLecturerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Add a new lecturer
    public static boolean addLecturer(Lecturer l) throws SQLException {
        String sql = "INSERT INTO lecturer (Lecturer_Name, Staff_ID, Lecturer_Email, Lecturer_Password, "
                   + "Lecturer_PhoneNum, Lecturer_OfficeNum, Lecturer_MeetingLink, Account_Status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, l.getLecturerName());
            ps.setString(2, l.getStaffId());
            ps.setString(3, l.getLecturerEmail());
            ps.setString(4, PasswordUtil.hashPassword(l.getLecturerPassword()));
            ps.setString(5, l.getLecturerPhoneNum());
            ps.setString(6, l.getLecturerOfficeNum());
            ps.setString(7, l.getLecturerMeetingLink());
            ps.setString(8, normalizeStatus(l.getAccountStatus()));
            return ps.executeUpdate() > 0;
        }
    }

    // Update lecturer by Admin (keeps existing password if blank)
    public static boolean updateLecturer(Lecturer l) throws SQLException {
        boolean changePassword = l.getLecturerPassword() != null && !l.getLecturerPassword().isBlank();
        String sql = changePassword
                ? "UPDATE lecturer SET Lecturer_Name = ?, Staff_ID = ?, Lecturer_Email = ?, Lecturer_Password = ?, Account_Status = ? WHERE LecturerID = ?"
                : "UPDATE lecturer SET Lecturer_Name = ?, Staff_ID = ?, Lecturer_Email = ?, Account_Status = ? WHERE LecturerID = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, l.getLecturerName());
            ps.setString(2, l.getStaffId());
            ps.setString(3, l.getLecturerEmail());
            if (changePassword) {
                ps.setString(4, PasswordUtil.hashPassword(l.getLecturerPassword()));
                ps.setString(5, normalizeStatus(l.getAccountStatus()));
                ps.setInt(6, l.getLecturerId());
            } else {
                ps.setString(4, normalizeStatus(l.getAccountStatus()));
                ps.setInt(5, l.getLecturerId());
            }
            return ps.executeUpdate() > 0;
        }
    }

    // Lecturer self-update profile information
    public static boolean updateLecturerInfo(int lecturerId, String name, String phoneNum,
                                             String officeNum, String meetingLink) throws SQLException {
        String sql = "UPDATE lecturer SET Lecturer_Name = ?, Lecturer_PhoneNum = ?, "
                   + "Lecturer_OfficeNum = ?, Lecturer_MeetingLink = ? WHERE LecturerID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, phoneNum);
            ps.setString(3, officeNum);
            ps.setString(4, meetingLink);
            ps.setInt(5, lecturerId);
            return ps.executeUpdate() > 0;
        }
    }

    // Delete lecturer by ID
    public static boolean deleteLecturer(int lecturerId) throws SQLException {
        String sql = "DELETE FROM lecturer WHERE LecturerID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, lecturerId);
            return ps.executeUpdate() > 0;
        }
    }

    // Count total lecturers for Admin dashboard card
    public static int countLecturers() throws SQLException {
        String sql = "SELECT COUNT(*) FROM lecturer";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private static Lecturer mapLecturer(ResultSet rs) throws SQLException {
        Lecturer l = new Lecturer();
        l.setLecturerId(rs.getInt("LecturerID"));
        l.setLecturerName(rs.getString("Lecturer_Name"));
        l.setStaffId(rs.getString("Staff_ID"));
        l.setLecturerEmail(rs.getString("Lecturer_Email"));
        l.setLecturerPhoneNum(rs.getString("Lecturer_PhoneNum"));
        l.setLecturerOfficeNum(rs.getString("Lecturer_OfficeNum"));
        l.setLecturerMeetingLink(rs.getString("Lecturer_MeetingLink"));
        l.setAccountStatus(rs.getString("Account_Status"));
        l.setCreatedAt(rs.getTimestamp("Created_At"));
        return l;
    }

    private static String normalizeStatus(String status) {
        return (status == null || status.isBlank()) ? "ACTIVE" : status.trim().toUpperCase();
    }
}