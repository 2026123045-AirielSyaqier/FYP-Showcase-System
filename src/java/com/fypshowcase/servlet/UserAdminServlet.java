package com.fypshowcase.servlet;

import com.fypshowcase.util.DBConnection;
import com.fypshowcase.util.PasswordUtil;
import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet(name = "UserAdminServlet", urlPatterns = {"/admin/users"})
public class UserAdminServlet extends HttpServlet {

    private boolean isAdmin(HttpServletRequest request) {
        HttpSession s = request.getSession(false);
        return s != null && "ADMIN".equals(s.getAttribute("role"));
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAdmin(request)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        request.getRequestDispatcher("/WEB-INF/admins/users.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAdmin(request)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        request.setCharacterEncoding("UTF-8");
        String name = String.valueOf(request.getParameter("fullName")).trim();
        String staff = String.valueOf(request.getParameter("staffNo")).trim();
        String email = String.valueOf(request.getParameter("email")).trim().toLowerCase();
        String password = String.valueOf(request.getParameter("password"));
        String message = "Lecturer account created.";
        if (name.isEmpty() || name.length() > 100 || staff.isEmpty() || staff.length() > 20
                || !email.contains("@") || email.length() > 100 || password.length() < 8) {
            message = "Check the details. The password needs at least 8 characters.";
        } else {
            try (Connection con = DBConnection.getConnection();
                    PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO app_user (full_name, email, password, role, staff_no) VALUES (?, ?, ?, 'LECTURER', ?)")) {
                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, PasswordUtil.hash(password));
                ps.setString(4, staff);
                ps.executeUpdate();
            } catch (SQLException e) {
                if (!"23505".equals(e.getSQLState())) {
                    throw new ServletException("Could not create the account", e);
                }
                message = "That email is already registered.";
            }
        }
        request.getSession().setAttribute("flash", message);
        response.sendRedirect(request.getContextPath() + "/admin/users");
    }
}
