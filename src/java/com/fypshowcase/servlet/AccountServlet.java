package com.fypshowcase.servlet;

import com.fypshowcase.util.DBConnection;
import com.fypshowcase.util.PasswordUtil;
import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet(name = "AccountServlet", urlPatterns = {"/account"})
public class AccountServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement("SELECT * FROM app_user WHERE user_id = ?")) {
            ps.setInt(1, (Integer) session.getAttribute("userId"));
            ResultSet rs = ps.executeQuery();
            rs.next();
            request.setAttribute("name", rs.getString("full_name"));
            request.setAttribute("email", rs.getString("email"));
            request.setAttribute("role", rs.getString("role"));
            request.setAttribute("since", rs.getTimestamp("created_at"));
            request.setAttribute("number", "STUDENT".equals(rs.getString("role"))
                    ? rs.getString("matric_no") : rs.getString("staff_no"));
        } catch (SQLException e) {
            throw new ServletException("Could not load the account", e);
        }
        request.getRequestDispatcher("/WEB-INF/account.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        int userId = (Integer) session.getAttribute("userId");
        String name = String.valueOf(request.getParameter("fullName")).trim();
        String email = String.valueOf(request.getParameter("email")).trim().toLowerCase();
        String current = String.valueOf(request.getParameter("current"));
        String password = String.valueOf(request.getParameter("password"));
        String message = "Account updated.";

        try (Connection con = DBConnection.getConnection()) {
            String stored;
            try (PreparedStatement ps = con.prepareStatement("SELECT password FROM app_user WHERE user_id = ?")) {
                ps.setInt(1, userId);
                ResultSet rs = ps.executeQuery();
                rs.next();
                stored = rs.getString(1);
            }
            if (!PasswordUtil.matches(current, stored)) {
                message = "Your current password is wrong. Nothing was changed.";
            } else if (name.isEmpty() || name.length() > 100 || !email.contains("@") || email.length() > 100) {
                message = "Enter a valid name and email.";
            } else if (!password.isEmpty() && (password.length() < 8
                    || !password.equals(request.getParameter("confirm")))) {
                message = "The new password needs 8 characters and both entries must match.";
            } else {
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE app_user SET full_name = ?, email = ?, password = ? WHERE user_id = ?")) {
                    ps.setString(1, name);
                    ps.setString(2, email);
                    ps.setString(3, password.isEmpty() ? stored : PasswordUtil.hash(password));
                    ps.setInt(4, userId);
                    ps.executeUpdate();
                    session.setAttribute("fullName", name);
                    if (!password.isEmpty()) {
                        new java.io.File(System.getProperty("user.home") + "/fyp-uploads/reset-" + userId).delete();
                    }
                }
            }
        } catch (SQLException e) {
            if (!"23505".equals(e.getSQLState())) {
                throw new ServletException("Could not update the account", e);
            }
            message = "That email is already used.";
        }
        session.setAttribute("flash", message);
        response.sendRedirect(request.getContextPath() + "/account");
    }
}