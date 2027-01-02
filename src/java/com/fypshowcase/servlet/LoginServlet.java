package com.fypshowcase.servlet;

import com.fypshowcase.dao.UserDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        email = email == null ? "" : email.trim();
        password = password == null ? "" : password;

        Map<String, Object> user;
        try {
            user = new UserDAO().login(email, password);
        } catch (SQLException e) {
            throw new ServletException("Could not log in", e);
        }

        String role = request.getParameter("role");
        if (user == null || !user.get("role").equals(role)) {
            request.setAttribute("error", "Wrong email, password or role. Please try again.");
            request.setAttribute("email", email);
            request.setAttribute("role", role);
            doGet(request, response);
            return;
        }

        HttpSession old = request.getSession(false);
        if (old != null) {
            old.invalidate();
        }
        HttpSession session = request.getSession(true);
        for (Map.Entry<String, Object> entry : user.entrySet()) {
            session.setAttribute(entry.getKey(), entry.getValue());
        }

        if (new java.io.File(System.getProperty("user.home") + "/fyp-uploads/reset-" + user.get("userId")).exists()) {
            session.setAttribute("flash", "Your password was reset by the admin. Please change it in My Account.");
        }
                String next = "ADMIN".equals(user.get("role")) ? "/admin/publication"
                : "STUDENT".equals(user.get("role")) ? "/student/portfolio" : "/home";
        response.sendRedirect(request.getContextPath() + next);
    }
}
