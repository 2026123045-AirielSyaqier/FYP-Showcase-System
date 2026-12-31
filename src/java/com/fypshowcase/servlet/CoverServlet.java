package com.fypshowcase.servlet;

import com.fypshowcase.dao.ProjectDAO;
import com.fypshowcase.model.Project;
import java.io.IOException;
import java.nio.file.*;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet(name = "CoverServlet", urlPatterns = {"/cover"})
public class CoverServlet extends HttpServlet {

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
            Path file = allowed ? Paths.get(System.getProperty("user.home"), "fyp-uploads", id + ".img") : null;
            if (file == null || !Files.exists(file)) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            byte[] data = Files.readAllBytes(file);
            response.setContentType(data[0] == (byte) 0x89 ? "image/png" : "image/jpeg");
            response.getOutputStream().write(data);
        } catch (SQLException e) {
            throw new ServletException("Could not load the cover image", e);
        }
    }
}