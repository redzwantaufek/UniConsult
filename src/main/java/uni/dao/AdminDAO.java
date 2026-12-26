package uni.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import uni.db.DBConnection;
import uni.db.PasswordUtil;
import uni.model.Admin;

public class AdminDAO {

    // Verify admin login
    public static Admin login(String email, String plainPassword) throws SQLException {
        String sql = "SELECT AdminID, Staff_Id, Staff_Name, Staff_Email, Staff_Password, Account_Status, Created_At "
                   + "FROM admin WHERE Staff_Email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("Staff_Password");
                    if (PasswordUtil.verifyPassword(plainPassword, storedHash)) {
                        Admin a = mapAdmin(rs);
                        a.setStaffPassword(null); // Do not store hash in session
                        return a;
                    }
                }
            }
        }
        return null;
    }

    // Retrieve all admins
    public static List<Admin> getAllAdmins() throws SQLException {
        List<Admin> admins = new ArrayList<>();
        String sql = "SELECT AdminID, Staff_Id, Staff_Name, Staff_Email, Account_Status, Created_At "
                   + "FROM admin ORDER BY AdminID ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                admins.add(mapAdmin(rs));
            }
        }
        return admins;
    }

    // Retrieve one admin by ID
    public static Admin getAdminById(int adminId) throws SQLException {
        String sql = "SELECT AdminID, Staff_Id, Staff_Name, Staff_Email, Account_Status, Created_At "
                   + "FROM admin WHERE AdminID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, adminId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapAdmin(rs);
                }
            }
        }
        return null;
    }

    // Check duplicate email or Staff_Id before insert/update
    public static boolean existsByEmailOrStaffId(String email, String staffId, int excludeAdminId) throws SQLException {
        String sql = "SELECT 1 FROM admin WHERE (Staff_Email = ? OR Staff_Id = ?) AND AdminID <> ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, staffId);
            ps.setInt(3, excludeAdminId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Add a new admin
    public static boolean addAdmin(Admin a) throws SQLException {
        String sql = "INSERT INTO admin (Staff_Id, Staff_Name, Staff_Email, Staff_Password, Account_Status) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, a.getStaffId());
            ps.setString(2, a.getStaffName());
            ps.setString(3, a.getStaffEmail());
            ps.setString(4, PasswordUtil.hashPassword(a.getStaffPassword()));
            ps.setString(5, normalizeStatus(a.getAccountStatus()));
            return ps.executeUpdate() > 0;
        }
    }

    // Update admin (keeps old password if field is left blank)
    public static boolean updateAdmin(Admin a) throws SQLException {
        boolean changePassword = a.getStaffPassword() != null && !a.getStaffPassword().isBlank();
        String sql = changePassword
                ? "UPDATE admin SET Staff_Id = ?, Staff_Name = ?, Staff_Email = ?, Staff_Password = ?, Account_Status = ? WHERE AdminID = ?"
                : "UPDATE admin SET Staff_Id = ?, Staff_Name = ?, Staff_Email = ?, Account_Status = ? WHERE AdminID = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, a.getStaffId());
            ps.setString(2, a.getStaffName());
            ps.setString(3, a.getStaffEmail());
            if (changePassword) {
                ps.setString(4, PasswordUtil.hashPassword(a.getStaffPassword()));
                ps.setString(5, normalizeStatus(a.getAccountStatus()));
                ps.setInt(6, a.getAdminId());
            } else {
                ps.setString(4, normalizeStatus(a.getAccountStatus()));
                ps.setInt(5, a.getAdminId());
            }
            return ps.executeUpdate() > 0;
        }
    }

    // Delete admin (blocks deleting the last remaining admin)
    public static boolean deleteAdmin(int adminId) throws SQLException {
        String countSql = "SELECT COUNT(*) FROM admin FOR UPDATE";
        String deleteSql = "DELETE FROM admin WHERE AdminID = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement countPs = conn.prepareStatement(countSql);
                     ResultSet rs = countPs.executeQuery()) {
                    if (rs.next() && rs.getInt(1) <= 1) {
                        conn.rollback();
                        return false;
                    }
                }
                try (PreparedStatement delPs = conn.prepareStatement(deleteSql)) {
                    delPs.setInt(1, adminId);
                    if (delPs.executeUpdate() > 0) {
                        conn.commit();
                        return true;
                    }
                }
                conn.rollback();
                return false;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // Count total admins for dashboard card
    public static int countAdmins() throws SQLException {
        String sql = "SELECT COUNT(*) FROM admin";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // Recent account activity rows: [0]=date, [1]=role, [2]=name, [3]=activity
    public static List<String[]> getRecentAccountActivity(int limit) throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = "(SELECT Created_At AS activity_date, 'Admin' AS role, Staff_Name AS user_name, 'Registered Admin Account' AS activity FROM admin) "
                   + "UNION ALL "
                   + "(SELECT Created_At AS activity_date, 'Lecturer' AS role, Lecturer_Name AS user_name, 'Registered Lecturer Account' AS activity FROM lecturer) "
                   + "UNION ALL "
                   + "(SELECT Created_At AS activity_date, 'Student' AS role, Student_Name AS user_name, 'Registered Student Account' AS activity FROM student_fyp) "
                   + "ORDER BY activity_date DESC LIMIT ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("activity_date");
                    list.add(new String[] {
                        ts == null ? "-" : ts.toString(),
                        rs.getString("role"),
                        rs.getString("user_name"),
                        rs.getString("activity")
                    });
                }
            }
        }
        return list;
    }

    private static Admin mapAdmin(ResultSet rs) throws SQLException {
        Admin a = new Admin();
        a.setAdminId(rs.getInt("AdminID"));
        a.setStaffId(rs.getString("Staff_Id"));
        a.setStaffName(rs.getString("Staff_Name"));
        a.setStaffEmail(rs.getString("Staff_Email"));
        a.setAccountStatus(rs.getString("Account_Status"));
        a.setCreatedAt(rs.getTimestamp("Created_At"));
        return a;
    }
    
 // Generate next Staff_Id automatically (ADM001, ADM002, ADM003...)
    public static String generateNextStaffId() throws SQLException {
        int maxNum = 0;
        String sql = "SELECT Staff_Id FROM admin WHERE Staff_Id LIKE 'ADM%'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String id = rs.getString("Staff_Id");
                if (id != null && id.length() > 3) {
                    try {
                        int num = Integer.parseInt(id.substring(3));
                        if (num > maxNum) {
                            maxNum = num;
                        }
                    } catch (NumberFormatException e) {
                        // Ignore non-numeric ADM values
                    }
                }
            }
        }
        return String.format("ADM%03d", maxNum + 1);
    }

    private static String normalizeStatus(String status) {
        return (status == null || status.isBlank()) ? "ACTIVE" : status.trim().toUpperCase();
    }
}