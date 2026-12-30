package com.fypshowcase.servlet;

import com.fypshowcase.dao.UserDAO;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "RegisterServlet", urlPatterns = {"/register"})
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String name = text(request, "fullName").trim();
        String matric = text(request, "matricNo").trim();
        String email = text(request, "email").trim();
        String password = text(request, "password");

        String error = null;
        if (name.isEmpty() || name.length() > 100) {
            error = "Enter your name (up to 100 characters).";
        } else if (matric.isEmpty() || matric.length() > 20) {
            error = "Enter your matric number (up to 20 characters).";
        } else if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+") || email.length() > 100) {
            error = "Enter a valid email address.";
        } else if (password.length() < 8) {
            error = "The password needs at least 8 characters.";
        } else if (!password.equals(text(request, "confirm"))) {
            error = "The passwords do not match.";
        } else {
            try {
                if (!new UserDAO().registerStudent(name, matric, email, password)) {
                    error = "That email is already registered.";
                }
            } catch (SQLException e) {
                throw new ServletException("Could not register", e);
            }
        }

        if (error != null) {
            request.setAttribute("error", error);
            doGet(request, response);
            return;
        }
        response.sendRedirect(request.getContextPath() + "/login?registered=1");
    }

    private String text(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value;
    }
}