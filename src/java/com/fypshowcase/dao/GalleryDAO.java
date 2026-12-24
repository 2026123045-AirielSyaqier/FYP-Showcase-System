package com.fypshowcase.dao;

import com.fypshowcase.model.Project;
import com.fypshowcase.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Read-only queries for the home page and gallery. Only PUBLISHED projects are public. */
public class GalleryDAO {

    private static final String SELECT_PUBLISHED
            = "SELECT p.project_id, p.title, p.description, p.view_count, d.domain_name "
            + "FROM project p JOIN tech_domain d ON p.domain_id = d.domain_id "
            + "WHERE p.status = 'PUBLISHED' ";

    /** Searches title and description. An empty keyword or domain means no filter. */
    public List<Project> search(String keyword, String domain) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_PUBLISHED);
        List<String> values = new ArrayList<>();

        if (!keyword.isEmpty()) {
            sql.append("AND (LOWER(p.title) LIKE ? ESCAPE '!' ")
               .append("OR LOWER(p.description) LIKE ? ESCAPE '!') ");
            // Treat % and _ typed by the user as normal characters.
            String pattern = "%" + keyword.toLowerCase()
                    .replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
            values.add(pattern);
            values.add(pattern);
        }
        if (!domain.isEmpty()) {
            sql.append("AND d.domain_name = ? ");
            values.add(domain);
        }
        sql.append("ORDER BY p.created_at DESC, p.project_id DESC");

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < values.size(); i++) {
                ps.setString(i + 1, values.get(i));
            }
            return readProjects(ps);
        }
    }

    public List<Project> findMostViewed() throws SQLException {
        String sql = SELECT_PUBLISHED + "ORDER BY p.view_count DESC FETCH FIRST 3 ROWS ONLY";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            return readProjects(ps);
        }
    }

    public List<String> findDomainNames() throws SQLException {
        String sql = "SELECT domain_name FROM tech_domain ORDER BY domain_id";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            List<String> names = new ArrayList<>();
            while (rs.next()) {
                names.add(rs.getString(1));
            }
            return names;
        }
    }

    public Map<String, Integer> findHomeStats() throws SQLException {
        Map<String, Integer> stats = new LinkedHashMap<>();
        try (Connection con = DBConnection.getConnection()) {
            stats.put("Published Projects",
                    count(con, "SELECT COUNT(*) FROM project WHERE status = 'PUBLISHED'"));
            stats.put("Project Views",
                    count(con, "SELECT COALESCE(SUM(view_count), 0) FROM project WHERE status = 'PUBLISHED'"));
            stats.put("Industry Partners",
                    count(con, "SELECT COUNT(*) FROM industry_partner"));
            stats.put("Technology Domains",
                    count(con, "SELECT COUNT(*) FROM tech_domain"));
        }
        return stats;
    }

    private int count(Connection con, String sql) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private List<Project> readProjects(PreparedStatement ps) throws SQLException {
        List<Project> projects = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Project p = new Project();
                p.setProjectId(rs.getInt("project_id"));
                p.setTitle(rs.getString("title"));
                p.setDescription(rs.getString("description"));
                p.setViewCount(rs.getInt("view_count"));
                p.setDomainName(rs.getString("domain_name"));
                projects.add(p);
            }
        }
        return projects;
    }
}
