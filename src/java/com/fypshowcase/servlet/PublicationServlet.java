package com.fypshowcase.servlet;

import com.fypshowcase.model.Project;
import com.fypshowcase.util.DBConnection;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name = "PublicationServlet", urlPatterns = {"/admin/publication"})
public class PublicationServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAdmin(request)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String sql = "SELECT p.project_id, p.title, u.full_name, p.status, AVG(g.final_score) AS score "
                + "FROM project p JOIN app_user u ON p.student_id = u.user_id "
                + "LEFT JOIN grade g ON p.project_id = g.project_id "
                + "GROUP BY p.project_id, p.title, u.full_name, p.status "
                + "ORDER BY p.project_id";

        List<Project> projects = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Project p = new Project();
                p.setProjectId(rs.getInt("project_id"));
                p.setTitle(rs.getString("title"));
                p.setFullName(rs.getString("full_name"));
                p.setStatus(rs.getString("status"));
                double score = rs.getDouble("score");
                p.setFinalScore(rs.wasNull() ? -1 : score); // -1 means not graded
                projects.add(p);
            }
        } catch (SQLException e) {
            throw new ServletException("Could not load the projects", e);
        }
        request.setAttribute("projects", projects);
        request.getRequestDispatcher("/WEB-INF/admins/publication.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAdmin(request)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");
        int id = Integer.parseInt(request.getParameter("projectId"));

        try (Connection con = DBConnection.getConnection()) {
            if ("update".equals(action)) {
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE project SET status = ? WHERE project_id = ?")) {
                    ps.setString(1, request.getParameter("status"));
                    ps.setInt(2, id);
                    ps.executeUpdate();
                }
            } else if ("delete".equals(action)) {
                try (PreparedStatement ps = con.prepareStatement(
                        "DELETE FROM project WHERE project_id = ?")) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }
                Files.deleteIfExists(Paths.get(System.getProperty("user.home"), "fyp-uploads", id + ".pdf"));
                Files.deleteIfExists(Paths.get(System.getProperty("user.home"), "fyp-uploads", id + ".img"));
            }
        } catch (SQLException e) {
            throw new ServletException("Could not change the project", e);
        }
        request.getSession().setAttribute("flash", "delete".equals(action) ? "Project deleted." : "Status updated.");
        response.sendRedirect(request.getContextPath() + "/admin/publication");
    }

    private boolean isAdmin(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && "ADMIN".equals(session.getAttribute("role"));
    }
}