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
        if ("reset".equals(request.getParameter("action"))) {
            String target = String.valueOf(request.getParameter("email")).trim().toLowerCase();
            String temp = String.valueOf(request.getParameter("password"));
            String result = "The temporary password needs at least 8 characters.";
            if (temp.length() >= 8) {
                try (Connection con = DBConnection.getConnection();
                    PreparedStatement ps = con.prepareStatement("UPDATE app_user SET password = ? WHERE LOWER(email) = ? AND role <> 'ADMIN'")) {
                    ps.setString(1, PasswordUtil.hash(temp));
                    ps.setString(2, target);
                    result = "No student or lecturer account uses that email.";
                    if (ps.executeUpdate() == 1) {
                        result = "Password reset. Give the user the temporary password.";
                        try (PreparedStatement find = con.prepareStatement("SELECT user_id FROM app_user WHERE LOWER(email) = ?")) {
                            find.setString(1, target);
                            java.sql.ResultSet rs = find.executeQuery();
                            rs.next();
                            java.io.File dir = new java.io.File(System.getProperty("user.home"), "fyp-uploads");
                            dir.mkdirs();
                            new java.io.File(dir, "reset-" + rs.getInt(1)).createNewFile();
                        }
                    }
                } catch (SQLException e) {
                    throw new ServletException("Could not reset the password", e);
                }
            }
            request.getSession().setAttribute("flash", result);
            response.sendRedirect(request.getContextPath() + "/admin/users");
            return;
        }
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
