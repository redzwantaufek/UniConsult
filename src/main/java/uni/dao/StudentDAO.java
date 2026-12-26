package uni.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import uni.db.DBConnection;
import uni.db.PasswordUtil;
import uni.model.StudentFyp;

public class StudentDAO {

    // Verify student login
    public static StudentFyp login(String email, String plainPassword) throws SQLException {
        String sql = "SELECT s.StudentMatric, s.Student_Name, s.Student_Email, s.Student_Password, "
                   + "s.LecturerID, s.Student_FYPTitle, s.Account_Status, s.Created_At, l.Lecturer_Name "
                   + "FROM student_fyp s "
                   + "LEFT JOIN lecturer l ON s.LecturerID = l.LecturerID "
                   + "WHERE s.Student_Email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("Student_Password");
                    if (PasswordUtil.verifyPassword(plainPassword, storedHash)) {
                        StudentFyp s = mapStudent(rs);
                        s.setStudentPassword(null);
                        return s;
                    }
                }
            }
        }
        return null;
    }

    // Retrieve all students with assigned supervisor name
    public static List<StudentFyp> getAllStudents() throws SQLException {
        List<StudentFyp> students = new ArrayList<>();
        String sql = "SELECT s.StudentMatric, s.Student_Name, s.Student_Email, s.LecturerID, "
                   + "s.Student_FYPTitle, s.Account_Status, s.Created_At, l.Lecturer_Name "
                   + "FROM student_fyp s "
                   + "LEFT JOIN lecturer l ON s.LecturerID = l.LecturerID "
                   + "ORDER BY s.StudentMatric ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                students.add(mapStudent(rs));
            }
        }
        return students;
    }

    // Retrieve one student by Matric ID
    public static StudentFyp getStudentByMatric(String matric) throws SQLException {
        String sql = "SELECT s.StudentMatric, s.Student_Name, s.Student_Email, s.LecturerID, "
                   + "s.Student_FYPTitle, s.Account_Status, s.Created_At, l.Lecturer_Name "
                   + "FROM student_fyp s "
                   + "LEFT JOIN lecturer l ON s.LecturerID = l.LecturerID "
                   + "WHERE s.StudentMatric = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, matric);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapStudent(rs);
                }
            }
        }
        return null;
    }

    // Retrieve students supervised by a lecturer
    public static List<StudentFyp> getStudentsByLecturer(int lecturerId) throws SQLException {
        List<StudentFyp> students = new ArrayList<>();
        String sql = "SELECT s.StudentMatric, s.Student_Name, s.Student_Email, s.LecturerID, "
                   + "s.Student_FYPTitle, s.Account_Status, s.Created_At, l.Lecturer_Name "
                   + "FROM student_fyp s "
                   + "LEFT JOIN lecturer l ON s.LecturerID = l.LecturerID "
                   + "WHERE s.LecturerID = ? ORDER BY s.Student_Name ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, lecturerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    students.add(mapStudent(rs));
                }
            }
        }
        return students;
    }

    // Search students by Matric ID or Name
    public static List<StudentFyp> searchStudents(String keyword) throws SQLException {
        List<StudentFyp> students = new ArrayList<>();
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        String sql = "SELECT s.StudentMatric, s.Student_Name, s.Student_Email, s.LecturerID, "
                   + "s.Student_FYPTitle, s.Account_Status, s.Created_At, l.Lecturer_Name "
                   + "FROM student_fyp s "
                   + "LEFT JOIN lecturer l ON s.LecturerID = l.LecturerID "
                   + "WHERE s.StudentMatric LIKE ? OR s.Student_Name LIKE ? "
                   + "ORDER BY s.StudentMatric ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    students.add(mapStudent(rs));
                }
            }
        }
        return students;
    }

    // Check duplicate email or matric (pass "" for excludeMatric on add)
    public static boolean existsByEmailOrMatric(String email, String matric, String excludeMatric) throws SQLException {
        String sql = "SELECT 1 FROM student_fyp WHERE (Student_Email = ? OR StudentMatric = ?) "
                   + "AND StudentMatric <> ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, matric);
            ps.setString(3, excludeMatric == null ? "" : excludeMatric);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Add a new student
    public static boolean addStudent(StudentFyp s) throws SQLException {
        String sql = "INSERT INTO student_fyp (StudentMatric, Student_Name, Student_Email, "
                   + "Student_Password, LecturerID, Student_FYPTitle, Account_Status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, s.getStudentMatric());
            ps.setString(2, s.getStudentName());
            ps.setString(3, s.getStudentEmail());
            ps.setString(4, PasswordUtil.hashPassword(s.getStudentPassword()));
            if (s.getLecturerId() == null) {
                ps.setNull(5, Types.INTEGER);
            } else {
                ps.setInt(5, s.getLecturerId());
            }
            ps.setString(6, s.getStudentFypTitle());
            ps.setString(7, normalizeStatus(s.getAccountStatus()));
            return ps.executeUpdate() > 0;
        }
    }

    // Update student by Admin (keeps existing password if blank)
    public static boolean updateStudent(StudentFyp s) throws SQLException {
        boolean changePassword = s.getStudentPassword() != null && !s.getStudentPassword().isBlank();
        String sql = changePassword
                ? "UPDATE student_fyp SET Student_Name = ?, Student_Email = ?, Student_Password = ?, Account_Status = ? WHERE StudentMatric = ?"
                : "UPDATE student_fyp SET Student_Name = ?, Student_Email = ?, Account_Status = ? WHERE StudentMatric = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, s.getStudentName());
            ps.setString(2, s.getStudentEmail());
            if (changePassword) {
                ps.setString(3, PasswordUtil.hashPassword(s.getStudentPassword()));
                ps.setString(4, normalizeStatus(s.getAccountStatus()));
                ps.setString(5, s.getStudentMatric());
            } else {
                ps.setString(3, normalizeStatus(s.getAccountStatus()));
                ps.setString(4, s.getStudentMatric());
            }
            return ps.executeUpdate() > 0;
        }
    }

    // Student updates their own FYP project title
    public static boolean updateFypTitle(String matric, String fypTitle) throws SQLException {
        String sql = "UPDATE student_fyp SET Student_FYPTitle = ? WHERE StudentMatric = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, fypTitle);
            ps.setString(2, matric);
            return ps.executeUpdate() > 0;
        }
    }

    // Assign supervisor only if student is currently unassigned (LecturerID IS NULL)
    public static boolean assignSupervisor(String matric, int lecturerId, String fypTitle) throws SQLException {
        String sql = "UPDATE student_fyp SET LecturerID = ?, Student_FYPTitle = ? "
                   + "WHERE StudentMatric = ? AND LecturerID IS NULL";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, lecturerId);
            ps.setString(2, fypTitle);
            ps.setString(3, matric);
            return ps.executeUpdate() > 0;
        }
    }

    // Lecturer updates FYP title for their own supervisee
    public static boolean updateSuperviseeTitle(String matric, int lecturerId, String fypTitle) throws SQLException {
        String sql = "UPDATE student_fyp SET Student_FYPTitle = ? "
                   + "WHERE StudentMatric = ? AND LecturerID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, fypTitle);
            ps.setString(2, matric);
            ps.setInt(3, lecturerId);
            return ps.executeUpdate() > 0;
        }
    }

    // Remove supervisee from lecturer (sets LecturerID back to NULL)
    public static boolean removeSupervisor(String matric, int lecturerId) throws SQLException {
        String sql = "UPDATE student_fyp SET LecturerID = NULL WHERE StudentMatric = ? AND LecturerID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, matric);
            ps.setInt(2, lecturerId);
            return ps.executeUpdate() > 0;
        }
    }

    // Delete student by Matric ID
    public static boolean deleteStudent(String matric) throws SQLException {
        String sql = "DELETE FROM student_fyp WHERE StudentMatric = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, matric);
            return ps.executeUpdate() > 0;
        }
    }

    // Count total students for Admin dashboard card
    public static int countStudents() throws SQLException {
        String sql = "SELECT COUNT(*) FROM student_fyp";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // Count supervised students for Lecturer dashboard card
    public static int countStudentsByLecturer(int lecturerId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM student_fyp WHERE LecturerID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, lecturerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private static StudentFyp mapStudent(ResultSet rs) throws SQLException {
        StudentFyp s = new StudentFyp();
        s.setStudentMatric(rs.getString("StudentMatric"));
        s.setStudentName(rs.getString("Student_Name"));
        s.setStudentEmail(rs.getString("Student_Email"));
        s.setLecturerId(rs.getObject("LecturerID", Integer.class)); // Keeps NULL as null
        s.setStudentFypTitle(rs.getString("Student_FYPTitle"));
        s.setAccountStatus(rs.getString("Account_Status"));
        s.setCreatedAt(rs.getTimestamp("Created_At"));
        s.setLecturerName(rs.getString("Lecturer_Name"));
        return s;
    }

    private static String normalizeStatus(String status) {
        return (status == null || status.isBlank()) ? "ACTIVE" : status.trim().toUpperCase();
    }
}