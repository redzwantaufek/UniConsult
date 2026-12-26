package uni.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.sql.SQLException;
import uni.dao.StudentDAO;
import uni.dao.TaskDAO;
import uni.model.Task;

/**
 * Servlet implementation class TaskController
 */
@WebServlet("/TaskController")
public class TaskController extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public TaskController() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");

        if ("lecturerList".equals(action)) {
            if (!checkRole(request, response, "LECTURER")) {
                return;
            }
            listTasksLecturer(request, response);
        } else if ("studentList".equals(action)) {
            if (!checkRole(request, response, "STUDENT")) {
                return;
            }
            listTasksStudent(request, response);
        } else if ("editTask".equals(action)) {
            if (!checkRole(request, response, "STUDENT")) {
                return;
            }
            editTaskForm(request, response);
        } else {
            response.sendRedirect("DashboardController");
        }
    }

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");

        if ("updateFypTitle".equals(action)) {
            if (!checkRole(request, response, "STUDENT")) {
                return;
            }
            updateFypTitle(request, response);
        } else if ("addTask".equals(action)) {
            if (!checkRole(request, response, "STUDENT")) {
                return;
            }
            addTask(request, response);
        } else if ("updateTask".equals(action)) {
            if (!checkRole(request, response, "STUDENT")) {
                return;
            }
            updateTask(request, response);
        } else if ("deleteTask".equals(action)) {
            if (!checkRole(request, response, "STUDENT")) {
                return;
            }
            deleteTask(request, response);
        } else if ("reviewTask".equals(action)) {
            if (!checkRole(request, response, "LECTURER")) {
                return;
            }
            reviewTask(request, response);
        } else {
            response.sendRedirect("DashboardController");
        }
    }

    // Lecturer: list tasks for supervised students with optional student filter
    protected void listTasksLecturer(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int lecturerId = (Integer) request.getSession().getAttribute("lecturerId");
        String filterStudent = trimParam(request.getParameter("filterStudent"));
        if ("ALL".equalsIgnoreCase(filterStudent)) {
            filterStudent = "";
        }

        request.setAttribute("selectedStudent", filterStudent.isEmpty() ? "ALL" : filterStudent);
        try {
            request.setAttribute("myStudents", StudentDAO.getStudentsByLecturer(lecturerId));
            request.setAttribute("tasks", TaskDAO.getTasksByLecturer(lecturerId, filterStudent));
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMsg", "Failed to load student tasks: " + e.getMessage());
        }
        request.getRequestDispatcher("lecturer_task.jsp").forward(request, response);
    }

    // Lecturer: post feedback comment and/or mark task VERIFIED
    protected void reviewTask(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession();
        int lecturerId = (Integer) session.getAttribute("lecturerId");
        String reviewAction = trimParam(request.getParameter("reviewAction")).toLowerCase();
        String svComment = trimParam(request.getParameter("svComment"));
        String filterStudent = trimParam(request.getParameter("filterStudent"));

        String redirectUrl = "TaskController?action=lecturerList";
        if (!filterStudent.isEmpty() && !"ALL".equalsIgnoreCase(filterStudent)) {
            redirectUrl += "&filterStudent=" + URLEncoder.encode(filterStudent, StandardCharsets.UTF_8);
        }

        int taskId;
        try {
            taskId = Integer.parseInt(request.getParameter("taskId"));
        } catch (NumberFormatException e) {
            session.setAttribute("errorMsg", "Invalid task ID.");
            response.sendRedirect(redirectUrl);
            return;
        }

        if ("comment".equals(reviewAction)) {
            if (svComment.isEmpty()) {
                session.setAttribute("errorMsg", "Please enter a feedback comment before posting.");
                response.sendRedirect(redirectUrl);
                return;
            }
        } else if (!"verify".equals(reviewAction)) {
            session.setAttribute("errorMsg", "Invalid review action.");
            response.sendRedirect(redirectUrl);
            return;
        }

        String newStatus = "verify".equals(reviewAction) ? "VERIFIED" : null;
        String commentToSave = svComment.isEmpty() ? null : svComment;

        try {
            if (TaskDAO.updateTaskReview(taskId, lecturerId, commentToSave, newStatus)) {
                session.setAttribute("successMsg",
                        "verify".equals(reviewAction)
                                ? "Task marked as VERIFIED."
                                : "Feedback comment saved.");
            } else {
                session.setAttribute("errorMsg", "Task not found or student is not under your supervision.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("errorMsg", "Database error: " + e.getMessage());
        }
        response.sendRedirect(redirectUrl);
    }

    // Student: view FYP title and task list
    protected void listTasksStudent(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String studentMatric = (String) request.getSession().getAttribute("studentMatric");
        try {
            request.setAttribute("student", StudentDAO.getStudentByMatric(studentMatric));
            request.setAttribute("tasks", TaskDAO.getTasksByStudent(studentMatric));
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMsg", "Failed to load task progress: " + e.getMessage());
        }
        request.getRequestDispatcher("student_task_progress.jsp").forward(request, response);
    }

    // Student: load one non-verified task into the edit form
    protected void editTaskForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        String studentMatric = (String) session.getAttribute("studentMatric");
        try {
            int taskId = Integer.parseInt(request.getParameter("taskId"));
            Task editTask = TaskDAO.getTaskById(taskId, studentMatric);
            if (editTask == null) {
                session.setAttribute("errorMsg", "Task not found.");
                response.sendRedirect("TaskController?action=studentList");
                return;
            }
            if ("VERIFIED".equalsIgnoreCase(editTask.getTaskStatus())) {
                session.setAttribute("errorMsg", "Verified tasks are locked and cannot be edited.");
                response.sendRedirect("TaskController?action=studentList");
                return;
            }
            request.setAttribute("editTask", editTask);
            request.setAttribute("student", StudentDAO.getStudentByMatric(studentMatric));
            request.setAttribute("tasks", TaskDAO.getTasksByStudent(studentMatric));
            request.getRequestDispatcher("student_task_progress.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            session.setAttribute("errorMsg", "Invalid task ID.");
            response.sendRedirect("TaskController?action=studentList");
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("errorMsg", "Database error: " + e.getMessage());
            response.sendRedirect("TaskController?action=studentList");
        }
    }

    // Student: update own FYP project title
    protected void updateFypTitle(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession();
        String studentMatric = (String) session.getAttribute("studentMatric");
        String fypTitle = trimParam(request.getParameter("studentFypTitle"));

        if (fypTitle.isEmpty()) {
            session.setAttribute("errorMsg", "Project title cannot be empty.");
            response.sendRedirect("TaskController?action=studentList");
            return;
        }

        try {
            if (StudentDAO.updateFypTitle(studentMatric, fypTitle)) {
                session.setAttribute("successMsg", "FYP project title updated.");
            } else {
                session.setAttribute("errorMsg", "Failed to update project title.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("errorMsg", "Database error: " + e.getMessage());
        }
        response.sendRedirect("TaskController?action=studentList");
    }

 // Student: add a new task
    protected void addTask(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession();
        String studentMatric = (String) session.getAttribute("studentMatric");
        String title = trimParam(request.getParameter("taskTitle"));
        String description = trimParam(request.getParameter("taskDescription"));
        String submissionLink = trimParam(request.getParameter("submissionLink"));
        String status = normalizeStudentStatus(request.getParameter("taskStatus"));
        Date targetDate = parseDate(request.getParameter("taskTargetDate"));

        if (title.isEmpty() || targetDate == null || status == null) {
            session.setAttribute("errorMsg", "Task title, valid target date, and status are required.");
            response.sendRedirect("TaskController?action=studentList");
            return;
        }
        if (!submissionLink.isEmpty() && !isValidHttpUrl(submissionLink)) {
            session.setAttribute("errorMsg", "Submission link must start with http:// or https:// (max 500 characters, no spaces).");
            response.sendRedirect("TaskController?action=studentList");
            return;
        }

        Task t = new Task();
        t.setTaskTitle(title);
        t.setTaskDescription(description.isEmpty() ? null : description);
        t.setSubmissionLink(submissionLink.isEmpty() ? null : submissionLink);
        t.setTaskStatus(status);
        t.setTaskTargetDate(targetDate);
        t.setStudentMatric(studentMatric);

        try {
            if (TaskDAO.addTask(t)) {
                session.setAttribute("successMsg", "Task created successfully.");
            } else {
                session.setAttribute("errorMsg", "Failed to create task.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("errorMsg", "Database error: " + e.getMessage());
        }
        response.sendRedirect("TaskController?action=studentList");
    }

 // Student: update own task (blocked once VERIFIED)
    protected void updateTask(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession();
        String studentMatric = (String) session.getAttribute("studentMatric");

        int taskId;
        try {
            taskId = Integer.parseInt(request.getParameter("taskId"));
        } catch (NumberFormatException e) {
            session.setAttribute("errorMsg", "Invalid task ID.");
            response.sendRedirect("TaskController?action=studentList");
            return;
        }

        String title = trimParam(request.getParameter("taskTitle"));
        String description = trimParam(request.getParameter("taskDescription"));
        String submissionLink = trimParam(request.getParameter("submissionLink"));
        String status = normalizeStudentStatus(request.getParameter("taskStatus"));
        Date targetDate = parseDate(request.getParameter("taskTargetDate"));

        if (title.isEmpty() || targetDate == null || status == null) {
            session.setAttribute("errorMsg", "Task title, valid target date, and status are required.");
            response.sendRedirect("TaskController?action=editTask&taskId=" + taskId);
            return;
        }
        if (!submissionLink.isEmpty() && !isValidHttpUrl(submissionLink)) {
            session.setAttribute("errorMsg", "Submission link must start with http:// or https:// (max 500 characters, no spaces).");
            response.sendRedirect("TaskController?action=editTask&taskId=" + taskId);
            return;
        }

        try {
            Task existing = TaskDAO.getTaskById(taskId, studentMatric);
            if (existing == null) {
                session.setAttribute("errorMsg", "Task not found.");
                response.sendRedirect("TaskController?action=studentList");
                return;
            }
            if ("VERIFIED".equalsIgnoreCase(existing.getTaskStatus())) {
                session.setAttribute("errorMsg", "Verified tasks are locked and cannot be edited.");
                response.sendRedirect("TaskController?action=studentList");
                return;
            }

            Task t = new Task();
            t.setTaskId(taskId);
            t.setTaskTitle(title);
            t.setTaskDescription(description.isEmpty() ? null : description);
            t.setSubmissionLink(submissionLink.isEmpty() ? null : submissionLink);
            t.setTaskStatus(status);
            t.setTaskTargetDate(targetDate);
            t.setStudentMatric(studentMatric);

            if (TaskDAO.updateTask(t)) {
                session.setAttribute("successMsg", "Task updated successfully.");
            } else {
                session.setAttribute("errorMsg", "Failed to update task.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("errorMsg", "Database error: " + e.getMessage());
        }
        response.sendRedirect("TaskController?action=studentList");
    }

    // Student: delete own task (blocked once VERIFIED)
    protected void deleteTask(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession();
        String studentMatric = (String) session.getAttribute("studentMatric");

        try {
            int taskId = Integer.parseInt(request.getParameter("taskId"));
            Task existing = TaskDAO.getTaskById(taskId, studentMatric);
            if (existing == null) {
                session.setAttribute("errorMsg", "Task not found.");
                response.sendRedirect("TaskController?action=studentList");
                return;
            }
            if ("VERIFIED".equalsIgnoreCase(existing.getTaskStatus())) {
                session.setAttribute("errorMsg", "Verified tasks are locked and cannot be deleted.");
                response.sendRedirect("TaskController?action=studentList");
                return;
            }

            if (TaskDAO.deleteTask(taskId, studentMatric)) {
                session.setAttribute("successMsg", "Task deleted successfully.");
            } else {
                session.setAttribute("errorMsg", "Failed to delete task.");
            }
        } catch (NumberFormatException e) {
            session.setAttribute("errorMsg", "Invalid task ID.");
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("errorMsg", "Database error: " + e.getMessage());
        }
        response.sendRedirect("TaskController?action=studentList");
    }

    private String normalizeStudentStatus(String raw) {
        String val = trimParam(raw).toUpperCase();
        if ("PENDING".equals(val) || "IN PROGRESS".equals(val) || "COMPLETED".equals(val)) {
            return val;
        }
        return null;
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
    
    private boolean isValidHttpUrl(String url) {
        if (url.length() > 500 || url.contains(" ")) {
            return false;
        }
        String lower = url.toLowerCase();
        return lower.startsWith("http://") || lower.startsWith("https://");
    }
}
