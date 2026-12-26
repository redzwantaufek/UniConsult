package uni.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import uni.dao.AdminDAO;
import uni.model.Admin;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Servlet implementation class AdminController
 */
@WebServlet("/AdminController")
public class AdminController extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public AdminController() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAdmin(request, response)) {
            return;
        }
        String action = request.getParameter("action");
        if (action == null || "list".equals(action)) {
            listAdmin(request, response);
        } else if ("edit".equals(action)) {
            editFormAdmin(request, response);
        } else {
            listAdmin(request, response);
        }
    }

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAdmin(request, response)) {
            return;
        }
        String action = request.getParameter("action");
        if ("add".equals(action)) {
            addAdmin(request, response);
        } else if ("update".equals(action)) {
            updateAdmin(request, response);
        } else if ("delete".equals(action)) {
            deleteAdmin(request, response);
        } else {
            response.sendRedirect("AdminController?action=list");
        }
    }
    
    protected void listAdmin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("admins", AdminDAO.getAllAdmins());
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMsg", "Failed to load admin list: " + e.getMessage());
        }
        request.getRequestDispatcher("admin_manage_admin.jsp").forward(request, response);
    }

    protected void editFormAdmin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            int adminId = Integer.parseInt(request.getParameter("adminId"));
            Admin editAdmin = AdminDAO.getAdminById(adminId);
            if (editAdmin == null) {
                request.getSession().setAttribute("errorMsg", "Admin record not found.");
                response.sendRedirect("AdminController?action=list");
                return;
            }
            request.setAttribute("editAdmin", editAdmin);
            request.setAttribute("admins", AdminDAO.getAllAdmins());
            request.getRequestDispatcher("admin_manage_admin.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            request.getSession().setAttribute("errorMsg", "Invalid Admin ID.");
            response.sendRedirect("AdminController?action=list");
        } catch (SQLException e) {
            e.printStackTrace();
            request.getSession().setAttribute("errorMsg", "Database error: " + e.getMessage());
            response.sendRedirect("AdminController?action=list");
        }
    }

    protected void addAdmin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        String staffName = trimParam(request.getParameter("staffName"));
        String staffEmail = trimParam(request.getParameter("staffEmail"));
        String staffPassword = request.getParameter("staffPassword");
        String accountStatus = trimParam(request.getParameter("accountStatus"));

        if (staffName.isEmpty() || staffEmail.isEmpty()
                || staffPassword == null || staffPassword.trim().length() < 6) {
            session.setAttribute("errorMsg", "Name, Email, and Password (min. 6 characters) are required.");
            response.sendRedirect("AdminController?action=list");
            return;
        }

        try {
            String staffId = AdminDAO.generateNextStaffId();
            if (AdminDAO.existsByEmailOrStaffId(staffEmail, staffId, 0)) {
                session.setAttribute("errorMsg", "Admin email already exists.");
                response.sendRedirect("AdminController?action=list");
                return;
            }

            Admin admin = new Admin();
            admin.setStaffId(staffId);
            admin.setStaffName(staffName);
            admin.setStaffEmail(staffEmail);
            admin.setStaffPassword(staffPassword);
            admin.setAccountStatus(accountStatus.isEmpty() ? "ACTIVE" : accountStatus);

            if (AdminDAO.addAdmin(admin)) {
                session.setAttribute("successMsg", "Admin added successfully (" + staffId + ").");
            } else {
                session.setAttribute("errorMsg", "Failed to add admin.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("errorMsg", "Database error: " + e.getMessage());
        }
        response.sendRedirect("AdminController?action=list");
    }

    protected void updateAdmin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        try {
            int adminId = Integer.parseInt(request.getParameter("adminId"));
            String staffName = trimParam(request.getParameter("staffName"));
            String staffEmail = trimParam(request.getParameter("staffEmail"));
            String staffPassword = request.getParameter("staffPassword"); // Optional on update
            String accountStatus = trimParam(request.getParameter("accountStatus"));

            if (staffName.isEmpty() || staffEmail.isEmpty()) {
                session.setAttribute("errorMsg", "Name and Email are required.");
                response.sendRedirect("AdminController?action=list");
                return;
            }

            Admin existing = AdminDAO.getAdminById(adminId);
            if (existing == null) {
                session.setAttribute("errorMsg", "Admin record not found.");
                response.sendRedirect("AdminController?action=list");
                return;
            }

            if (AdminDAO.existsByEmailOrStaffId(staffEmail, existing.getStaffId(), adminId)) {
                session.setAttribute("errorMsg", "Email already belongs to another admin.");
                response.sendRedirect("AdminController?action=list");
                return;
            }

            Admin admin = new Admin();
            admin.setAdminId(adminId);
            admin.setStaffId(existing.getStaffId()); // Keep original auto-generated Staff_Id
            admin.setStaffName(staffName);
            admin.setStaffEmail(staffEmail);
            admin.setStaffPassword(staffPassword);
            admin.setAccountStatus(accountStatus.isEmpty() ? "ACTIVE" : accountStatus);

            if (AdminDAO.updateAdmin(admin)) {
                session.setAttribute("successMsg", "Admin updated successfully.");
            } else {
                session.setAttribute("errorMsg", "Admin record not found.");
            }
        } catch (NumberFormatException e) {
            session.setAttribute("errorMsg", "Invalid Admin ID.");
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("errorMsg", "Database error: " + e.getMessage());
        }
        response.sendRedirect("AdminController?action=list");
    }

    protected void deleteAdmin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        int currentAdminId = (Integer) session.getAttribute("adminId");
        try {
            int adminId = Integer.parseInt(request.getParameter("adminId"));
            if (adminId == currentAdminId) {
                session.setAttribute("errorMsg", "You cannot delete the account you are currently logged in with.");
                response.sendRedirect("AdminController?action=list");
                return;
            }

            if (AdminDAO.deleteAdmin(adminId)) {
                session.setAttribute("successMsg", "Admin deleted successfully.");
            } else {
                session.setAttribute("errorMsg", "Cannot delete the last remaining admin or record not found.");
            }
        } catch (NumberFormatException e) {
            session.setAttribute("errorMsg", "Invalid Admin ID.");
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("errorMsg", "Database error: " + e.getMessage());
        }
        response.sendRedirect("AdminController?action=list");
    }

    private boolean isAdmin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equals(session.getAttribute("role"))) {
            response.sendRedirect("AuthController?action=loginPage");
            return false;
        }
        return true;
    }

    private String trimParam(String value) {
        return value == null ? "" : value.trim();
    }
}