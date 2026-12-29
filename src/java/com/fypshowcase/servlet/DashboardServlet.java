package com.fypshowcase.servlet; // Change to match your project's servlet package

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// If using Tomcat 10+ / GlassFish 7+, change javax.servlet.* to jakarta.servlet.*
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "DashboardServlet", urlPatterns = {"/admin/dashboard"})
public class DashboardServlet extends HttpServlet {

    // Match these to your NetBeans Services > Databases > fypshowcase connection properties
    // (Or replace getConnection() with your team's DBConnection.getConnection() helper)
    private static final String DB_URL  = "jdbc:derby://localhost:1527/fypshowcase";
    private static final String DB_USER = "app";
    private static final String DB_PASS = "app";

    private Connection getConnection() throws SQLException, ClassNotFoundException {
        Class.forName("org.apache.derby.jdbc.ClientDriver");
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        javax.servlet.http.HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equals(session.getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int publishedCount = 0;
        int totalViews = 0;
        int engagedPartners = 0;

        
        List<Map<String, Object>> mostViewedProjects = new ArrayList<>();
        List<Map<String, Object>> domainStats = new ArrayList<>();
        List<Map<String, Object>> industryEngagements = new ArrayList<>();

        String sqlKpiProjects =
                "SELECT COUNT(*) AS published_count, " +
                "       COALESCE(SUM(view_count), 0) AS total_views " +
                "FROM project " +
                "WHERE status = 'PUBLISHED'";

        String sqlKpiPartners =
                "SELECT COUNT(DISTINCT partner_id) AS engaged_partners " +
                "FROM industry_engagement";

        String sqlMostViewed =
                "SELECT title, view_count " +
                "FROM project " +
                "WHERE status = 'PUBLISHED' " +
                "ORDER BY view_count DESC, title ASC " +
                "FETCH FIRST 5 ROWS ONLY";

        String sqlDomains =
                "SELECT td.domain_name, COUNT(p.project_id) AS project_count " +
                "FROM tech_domain td " +
                "LEFT JOIN project p " +
                "       ON td.domain_id = p.domain_id AND p.status = 'PUBLISHED' " +
                "GROUP BY td.domain_id, td.domain_name " +
                "ORDER BY COUNT(p.project_id) DESC, td.domain_name ASC";

        String sqlIndustry =
                "SELECT ip.company_name, " +
                "       SUM(CASE WHEN ie.engagement_type = 'VIEW' THEN 1 ELSE 0 END) AS views, " +
                "       SUM(CASE WHEN ie.engagement_type = 'BOOKMARK' THEN 1 ELSE 0 END) AS bookmarks, " +
                "       SUM(CASE WHEN ie.engagement_type = 'CONTACT' THEN 1 ELSE 0 END) AS contacts " +
                "FROM industry_partner ip " +
                "LEFT JOIN industry_engagement ie ON ip.partner_id = ie.partner_id " +
                "GROUP BY ip.partner_id, ip.company_name " +
                "ORDER BY COUNT(ie.engagement_id) DESC, ip.company_name ASC";

        try (Connection conn = getConnection()) {

            // 1. KPI: Published Projects & Total Views
            try (PreparedStatement ps = conn.prepareStatement(sqlKpiProjects);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    publishedCount = rs.getInt("published_count");
                    totalViews = rs.getInt("total_views");
                }
            }

            // 2. KPI: Industry Partners Engaged
            try (PreparedStatement ps = conn.prepareStatement(sqlKpiPartners);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    engagedPartners = rs.getInt("engaged_partners");
                }
            }

            // 3. Most Viewed Projects
            int maxViews = 0;
            try (PreparedStatement ps = conn.prepareStatement(sqlMostViewed);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int views = rs.getInt("view_count");
                    if (views > maxViews) {
                        maxViews = views;
                    }
                    Map<String, Object> row = new HashMap<>();
                    row.put("title", rs.getString("title"));
                    row.put("views", views);
                    mostViewedProjects.add(row);
                }
            }
            for (Map<String, Object> row : mostViewedProjects) {
                int views = (int) row.get("views");
                int percent = (maxViews > 0) ? (int) Math.round((views * 100.0) / maxViews) : 0;
                row.put("percent", percent);
            }

            // 4. Projects by Technology Domain
            int maxDomainCount = 0;
            try (PreparedStatement ps = conn.prepareStatement(sqlDomains);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int count = rs.getInt("project_count");
                    if (count > maxDomainCount) {
                        maxDomainCount = count;
                    }
                    Map<String, Object> row = new HashMap<>();
                    row.put("name", rs.getString("domain_name"));
                    row.put("count", count);
                    domainStats.add(row);
                }
            }
            for (Map<String, Object> row : domainStats) {
                int count = (int) row.get("count");
                int percent = (maxDomainCount > 0) ? (int) Math.round((count * 100.0) / maxDomainCount) : 0;
                row.put("percent", percent);
            }

            // 5. Industry Engagement Table
            try (PreparedStatement ps = conn.prepareStatement(sqlIndustry);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("company", rs.getString("company_name"));
                    row.put("views", rs.getInt("views"));
                    row.put("bookmarks", rs.getInt("bookmarks"));
                    row.put("contacts", rs.getInt("contacts"));
                    industryEngagements.add(row);
                }
            }

        } catch (ClassNotFoundException | SQLException ex) {
            ex.printStackTrace();
            request.setAttribute("errorMessage", "Unable to load dashboard data: " + ex.getMessage());
        }

        request.setAttribute("publishedCount", publishedCount);
        request.setAttribute("totalViews", totalViews);
        request.setAttribute("engagedPartners", engagedPartners);
        request.setAttribute("mostViewedProjects", mostViewedProjects);
        request.setAttribute("domainStats", domainStats);
        request.setAttribute("industryEngagements", industryEngagements);

        // Update path if dashboard.jsp is inside a subfolder (e.g., /WEB-INF/dashboard.jsp)
        request.getRequestDispatcher("/WEB-INF/admins/dashboard.jsp").forward(request, response);
    }
}