package com.fypshowcase.servlet;

import com.fypshowcase.util.DBConnection;
import com.fypshowcase.dao.ProjectDAO;
import com.fypshowcase.model.Project;
import java.nio.file.*;
import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet(name = "ReportServlet", urlPatterns = {"/report"})
public class ReportServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer id = ProjectDetailServlet.parseId(request.getParameter("id"));
        HttpSession session = request.getSession(false);
        Object role = session == null ? null : session.getAttribute("role");
        Object userId = session == null ? null : session.getAttribute("userId");
        try {
            Project p = id == null ? null : new ProjectDAO().findById(id);
            boolean allowed = p != null && ("PUBLISHED".equals(p.getStatus())
                    || "LECTURER".equals(role) || "ADMIN".equals(role)
                    || (userId != null && (Integer) userId == p.getStudentId()));
            Path file = allowed ? Paths.get(System.getProperty("user.home"), "fyp-uploads", id + ".pdf") : null;
            if (file == null || !Files.exists(file)) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "inline; filename=report-" + id + ".pdf");
            Files.copy(file, response.getOutputStream());
        } catch (SQLException e) {
            throw new ServletException("Could not open the report", e);
        }
    }
}
