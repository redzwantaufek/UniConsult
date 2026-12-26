package uni.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import uni.db.DBConnection;
import uni.model.Task;

public class TaskDAO {

    // Retrieve all tasks belonging to a student
    public static List<Task> getTasksByStudent(String studentMatric) throws SQLException {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT t.TaskID, t.Task_title, t.Task_Description, t.Submission_Link, t.Task_Status, "
                   + "t.SV_Comment, t.Task_TargetDate, t.StudentMatric, s.Student_Name "
                   + "FROM task t INNER JOIN student_fyp s ON t.StudentMatric = s.StudentMatric "
                   + "WHERE t.StudentMatric = ? ORDER BY t.Task_TargetDate ASC, t.TaskID DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, studentMatric);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tasks.add(mapTask(rs));
                }
            }
        }
        return tasks;
    }

    // Retrieve tasks for a lecturer's supervisees (pass null or "" to show all)
    public static List<Task> getTasksByLecturer(int lecturerId, String filterStudentMatric) throws SQLException {
        List<Task> tasks = new ArrayList<>();
        boolean filter = filterStudentMatric != null && !filterStudentMatric.isBlank();
        String sql = "SELECT t.TaskID, t.Task_title, t.Task_Description, t.Submission_Link, t.Task_Status, "
                   + "t.SV_Comment, t.Task_TargetDate, t.StudentMatric, s.Student_Name "
                   + "FROM task t INNER JOIN student_fyp s ON t.StudentMatric = s.StudentMatric "
                   + "WHERE s.LecturerID = ? "
                   + (filter ? "AND t.StudentMatric = ? " : "")
                   + "ORDER BY s.Student_Name ASC, t.Task_TargetDate ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, lecturerId);
            if (filter) {
                ps.setString(2, filterStudentMatric.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tasks.add(mapTask(rs));
                }
            }
        }
        return tasks;
    }

    // Retrieve one task owned by the logged-in student
    public static Task getTaskById(int taskId, String studentMatric) throws SQLException {
        String sql = "SELECT t.TaskID, t.Task_title, t.Task_Description, t.Submission_Link, t.Task_Status, "
                   + "t.SV_Comment, t.Task_TargetDate, t.StudentMatric, s.Student_Name "
                   + "FROM task t INNER JOIN student_fyp s ON t.StudentMatric = s.StudentMatric "
                   + "WHERE t.TaskID = ? AND t.StudentMatric = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, taskId);
            ps.setString(2, studentMatric);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapTask(rs);
                }
            }
        }
        return null;
    }

    // Add a new task
    public static boolean addTask(Task t) throws SQLException {
        String sql = "INSERT INTO task (Task_title, Task_Description, Submission_Link, Task_Status, "
                   + "Task_TargetDate, StudentMatric) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, t.getTaskTitle());
            ps.setString(2, t.getTaskDescription());
            if (t.getSubmissionLink() == null || t.getSubmissionLink().isBlank()) {
                ps.setNull(3, Types.VARCHAR);
            } else {
                ps.setString(3, t.getSubmissionLink().trim());
            }
            ps.setString(4, normalizeStatus(t.getTaskStatus()));
            if (t.getTaskTargetDate() == null) {
                ps.setNull(5, Types.DATE);
            } else {
                ps.setDate(5, t.getTaskTargetDate());
            }
            ps.setString(6, t.getStudentMatric());
            return ps.executeUpdate() > 0;
        }
    }

    // Update task owned by student
    public static boolean updateTask(Task t) throws SQLException {
        String sql = "UPDATE task SET Task_title = ?, Task_Description = ?, Submission_Link = ?, "
                   + "Task_Status = ?, Task_TargetDate = ? WHERE TaskID = ? AND StudentMatric = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, t.getTaskTitle());
            ps.setString(2, t.getTaskDescription());
            if (t.getSubmissionLink() == null || t.getSubmissionLink().isBlank()) {
                ps.setNull(3, Types.VARCHAR);
            } else {
                ps.setString(3, t.getSubmissionLink().trim());
            }
            ps.setString(4, normalizeStatus(t.getTaskStatus()));
            if (t.getTaskTargetDate() == null) {
                ps.setNull(5, Types.DATE);
            } else {
                ps.setDate(5, t.getTaskTargetDate());
            }
            ps.setInt(6, t.getTaskId());
            ps.setString(7, t.getStudentMatric());
            return ps.executeUpdate() > 0;
        }
    }

    // Lecturer posts feedback comment and optionally marks VERIFIED
    public static boolean updateTaskReview(int taskId, int lecturerId,
                                           String svComment, String newStatus) throws SQLException {
        boolean updateStatus = newStatus != null && !newStatus.isBlank();
        String sql = "UPDATE task t INNER JOIN student_fyp s ON t.StudentMatric = s.StudentMatric "
                   + "SET t.SV_Comment = ?" + (updateStatus ? ", t.Task_Status = ? " : " ")
                   + "WHERE t.TaskID = ? AND s.LecturerID = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, svComment);
            if (updateStatus) {
                ps.setString(2, newStatus.trim().toUpperCase());
                ps.setInt(3, taskId);
                ps.setInt(4, lecturerId);
            } else {
                ps.setInt(2, taskId);
                ps.setInt(3, lecturerId);
            }
            return ps.executeUpdate() > 0;
        }
    }

    // Delete task owned by student
    public static boolean deleteTask(int taskId, String studentMatric) throws SQLException {
        String sql = "DELETE FROM task WHERE TaskID = ? AND StudentMatric = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, taskId);
            ps.setString(2, studentMatric);
            return ps.executeUpdate() > 0;
        }
    }

    // Count active tasks (PENDING or IN PROGRESS) for Lecturer dashboard card
    public static int countActiveTasksByLecturer(int lecturerId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM task t "
                   + "INNER JOIN student_fyp s ON t.StudentMatric = s.StudentMatric "
                   + "WHERE s.LecturerID = ? AND t.Task_Status IN ('PENDING', 'IN PROGRESS')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, lecturerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    // Returns [0]=PENDING, [1]=IN PROGRESS, [2]=COMPLETED, [3]=VERIFIED
    public static int[] countTasksByStatusForStudent(String studentMatric) throws SQLException {
        int[] counts = new int[4];
        String sql = "SELECT Task_Status, COUNT(*) FROM task WHERE StudentMatric = ? GROUP BY Task_Status";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, studentMatric);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String status = rs.getString(1);
                    int cnt = rs.getInt(2);
                    if (status == null) {
                        continue;
                    }
                    switch (status.toUpperCase()) {
                        case "PENDING":     counts[0] = cnt; break;
                        case "IN PROGRESS": counts[1] = cnt; break;
                        case "COMPLETED":   counts[2] = cnt; break;
                        case "VERIFIED":    counts[3] = cnt; break;
                        default: break;
                    }
                }
            }
        }
        return counts;
    }
    
 // Returns [0]=PENDING, [1]=IN PROGRESS, [2]=COMPLETED, [3]=VERIFIED for lecturer's supervisees
    public static int[] countTasksByStatusForLecturer(int lecturerId) throws SQLException {
        int[] counts = new int[4];
        String sql = "SELECT t.Task_Status, COUNT(*) FROM task t "
                   + "INNER JOIN student_fyp s ON t.StudentMatric = s.StudentMatric "
                   + "WHERE s.LecturerID = ? GROUP BY t.Task_Status";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, lecturerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String status = rs.getString(1);
                    int cnt = rs.getInt(2);
                    if (status == null) {
                        continue;
                    }
                    switch (status.toUpperCase()) {
                        case "PENDING":     counts[0] = cnt; break;
                        case "IN PROGRESS": counts[1] = cnt; break;
                        case "COMPLETED":   counts[2] = cnt; break;
                        case "VERIFIED":    counts[3] = cnt; break;
                        default: break;
                    }
                }
            }
        }
        return counts;
    }
    
 // Returns [0]=student names, [1]=PENDING, [2]=IN PROGRESS, [3]=COMPLETED, [4]=VERIFIED
 	public static String[] getSuperviseeTaskChartData(int lecturerId) throws SQLException {
 		StringBuilder labels = new StringBuilder();
 		StringBuilder pending = new StringBuilder();
 		StringBuilder inProgress = new StringBuilder();
 		StringBuilder completed = new StringBuilder();
 		StringBuilder verified = new StringBuilder();

 		String sql = "SELECT s.Student_Name, "
 				+ "SUM(CASE WHEN UPPER(t.Task_Status) = 'PENDING' THEN 1 ELSE 0 END) AS pending_cnt, "
 				+ "SUM(CASE WHEN UPPER(t.Task_Status) = 'IN PROGRESS' THEN 1 ELSE 0 END) AS progress_cnt, "
 				+ "SUM(CASE WHEN UPPER(t.Task_Status) = 'COMPLETED' THEN 1 ELSE 0 END) AS completed_cnt, "
 				+ "SUM(CASE WHEN UPPER(t.Task_Status) = 'VERIFIED' THEN 1 ELSE 0 END) AS verified_cnt "
 				+ "FROM student_fyp s "
 				+ "LEFT JOIN task t ON s.StudentMatric = t.StudentMatric "
 				+ "WHERE s.LecturerID = ? "
 				+ "GROUP BY s.StudentMatric, s.Student_Name "
 				+ "ORDER BY s.Student_Name ASC";

 		try (Connection conn = DBConnection.getConnection();
 				PreparedStatement ps = conn.prepareStatement(sql)) {
 			ps.setInt(1, lecturerId);
 			try (ResultSet rs = ps.executeQuery()) {
 				boolean first = true;
 				while (rs.next()) {
 					if (!first) {
 						labels.append(",");
 						pending.append(",");
 						inProgress.append(",");
 						completed.append(",");
 						verified.append(",");
 					}
 					labels.append("'").append(escapeJs(rs.getString("Student_Name"))).append("'");
 					pending.append(rs.getInt("pending_cnt"));
 					inProgress.append(rs.getInt("progress_cnt"));
 					completed.append(rs.getInt("completed_cnt"));
 					verified.append(rs.getInt("verified_cnt"));
 					first = false;
 				}
 			}
 		}
 		return new String[] {
 				labels.toString(),
 				pending.toString(),
 				inProgress.toString(),
 				completed.toString(),
 				verified.toString()
 		};
 	}

 	private static String escapeJs(String value) {
 		if (value == null) {
 			return "";
 		}
 		return value.replace("\\", "\\\\")
 				.replace("'", "\\'")
 				.replace("\"", "\\\"")
 				.replace("\r", " ")
 				.replace("\n", " ")
 				.replace("<", "\\x3c");
 	}

    private static Task mapTask(ResultSet rs) throws SQLException {
        Task t = new Task();
        t.setTaskId(rs.getInt("TaskID"));
        t.setTaskTitle(rs.getString("Task_title"));
        t.setTaskDescription(rs.getString("Task_Description"));
        t.setSubmissionLink(rs.getString("Submission_Link"));
        t.setTaskStatus(rs.getString("Task_Status"));
        t.setSvComment(rs.getString("SV_Comment"));
        t.setTaskTargetDate(rs.getDate("Task_TargetDate"));
        t.setStudentMatric(rs.getString("StudentMatric"));
        t.setStudentName(rs.getString("Student_Name"));
        return t;
    }

    private static String normalizeStatus(String status) {
        return (status == null || status.isBlank()) ? "PENDING" : status.trim().toUpperCase();
    }
}