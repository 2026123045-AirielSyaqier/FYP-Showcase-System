package com.fypshowcase.servlet;

import com.fypshowcase.dao.DashboardExtras;
import com.fypshowcase.util.DBConnection;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name = "DashboardExportServlet", urlPatterns = {"/admin/export"})
public class DashboardExportServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equals(session.getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        String sql = "SELECT p.title, u.full_name, p.status, p.view_count FROM project p "
                + "JOIN app_user u ON p.student_id = u.user_id ORDER BY p.project_id";
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=projects.csv");
        try (Connection con = DBConnection.getConnection()) {
            PrintWriter out = response.getWriter();
            out.print("Title,Student,Status,Views\r\n");
            for (Map<String, Object> row : DashboardExtras.rows(con, sql)) {
                StringBuilder line = new StringBuilder();
                for (Object value : row.values()) {
                    String text = String.valueOf(value);
                    if (text.matches("(?s)^[=+\\-@].*")) {
                        text = "'" + text; // stop Excel treating it as a formula
                    }
                    line.append(line.length() == 0 ? "" : ",")
                            .append('"').append(text.replace("\"", "\"\"")).append('"');
                }
                out.print(line.append("\r\n"));
            }
        } catch (SQLException e) {
            throw new ServletException("Could not export the projects", e);
        }
    }
}