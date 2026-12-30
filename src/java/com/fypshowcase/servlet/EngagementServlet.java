package com.fypshowcase.servlet;

import com.fypshowcase.util.DBConnection;
import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet(name = "EngagementServlet", urlPatterns = {"/engage"})
public class EngagementServlet extends HttpServlet {

    static void record(int partnerId, int projectId, String type) throws SQLException {
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO industry_engagement (partner_id, project_id, engagement_type) VALUES (?, ?, ?)")) {
            ps.setInt(1, partnerId);
            ps.setInt(2, projectId);
            ps.setString(3, type);
            ps.executeUpdate();
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        Integer id = ProjectDetailServlet.parseId(request.getParameter("projectId"));
        String company = String.valueOf(request.getParameter("company")).trim();
        String email = String.valueOf(request.getParameter("email")).trim().toLowerCase();
        String type = request.getParameter("type");
        if (id == null || company.isEmpty() || company.length() > 100 || !email.contains("@")
                || email.length() > 100 || !("BOOKMARK".equals(type) || "CONTACT".equals(type))) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        try (Connection con = DBConnection.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT 1 FROM project WHERE project_id = ? AND status = 'PUBLISHED'")) {
                ps.setInt(1, id);
                if (!ps.executeQuery().next()) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
            }
            int partnerId = 0;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT partner_id FROM industry_partner WHERE LOWER(company_name) = ? AND LOWER(contact_email) = ?")) {
                ps.setString(1, company.toLowerCase());
                ps.setString(2, email);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    partnerId = rs.getInt(1);
                }
            }
            if (partnerId == 0) {
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO industry_partner (company_name, contact_email) VALUES (?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, company);
                    ps.setString(2, email);
                    ps.executeUpdate();
                    ResultSet keys = ps.getGeneratedKeys();
                    keys.next();
                    partnerId = keys.getInt(1);
                }
            }
            String sector = String.valueOf(request.getParameter("sector")).trim();
            if (!sector.isEmpty() && sector.length() <= 100) {
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE industry_partner SET industry_sector = ? WHERE partner_id = ?")) {
                    ps.setString(1, sector);
                    ps.setInt(2, partnerId);
                    ps.executeUpdate();
                }
            }
            record(partnerId, id, type);
            request.getSession().setAttribute("partnerId", partnerId);
            request.getSession().setAttribute("flash",
                    "CONTACT".equals(type) ? "Your interest has been recorded." : "Project bookmarked.");
        } catch (SQLException e) {
            throw new ServletException("Could not save your response", e);
        }
        response.sendRedirect(request.getContextPath() + "/project?id=" + id);
    }
}
