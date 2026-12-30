package com.fypshowcase.dao;

import com.fypshowcase.model.Project;
import com.fypshowcase.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PortfolioDAO {

    public Map<Integer, String> findDomains() throws SQLException {
        String sql = "SELECT domain_id, domain_name FROM tech_domain ORDER BY domain_id";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            Map<Integer, String> domains = new LinkedHashMap<>();
            while (rs.next()) {
                domains.put(rs.getInt(1), rs.getString(2));
            }
            return domains;
        }
    }

    public List<Project> findByStudent(int studentId) throws SQLException {
        String sql = "SELECT p.project_id, p.title, p.status, d.domain_name, p.created_at "
                + "FROM project p JOIN tech_domain d ON p.domain_id = d.domain_id "
                + "WHERE p.student_id = ? ORDER BY p.project_id";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Project> projects = new ArrayList<>();
                while (rs.next()) {
                    Project p = new Project();
                    p.setProjectId(rs.getInt("project_id"));
                    p.setTitle(rs.getString("title"));
                    p.setStatus(rs.getString("status"));
                    p.setDomainName(rs.getString("domain_name"));
                    p.setCreatedAt(rs.getTimestamp("created_at"));
                    projects.add(p);
                }
                return projects;
            }
        }
    }

    public int create(int studentId, int domainId, String title, String description,
            String demoUrl, String githubUrl) throws SQLException {
        String sql = "INSERT INTO project (student_id, domain_id, title, description, demo_url, github_url) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, studentId);
            ps.setInt(2, domainId);
            ps.setString(3, title);
            ps.setString(4, description);
            ps.setString(5, demoUrl);
            ps.setString(6, githubUrl);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    public boolean deletePending(int projectId, int studentId) throws SQLException {
        String sql = "DELETE FROM project WHERE project_id = ? AND student_id = ? AND status = 'PENDING'";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            ps.setInt(2, studentId);
            return ps.executeUpdate() == 1;
        }
    }

    /** The student's own PENDING project, or null. */
    public Map<String, Object> findPending(int projectId, int studentId) throws SQLException {
        String sql = "SELECT project_id, domain_id, title, description, demo_url, github_url FROM project "
                + "WHERE project_id = ? AND student_id = ? AND status = 'PENDING'";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            ps.setInt(2, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Map<String, Object> p = new LinkedHashMap<>();
                p.put("id", rs.getInt(1));
                p.put("domainId", rs.getInt(2));
                p.put("title", rs.getString(3));
                p.put("description", rs.getString(4));
                p.put("demoUrl", rs.getString(5));
                p.put("githubUrl", rs.getString(6));
                return p;
            }
        }
    }

    public boolean updatePending(int projectId, int studentId, int domainId, String title,
            String description, String demoUrl, String githubUrl) throws SQLException {
        String sql = "UPDATE project SET domain_id = ?, title = ?, description = ?, demo_url = ?, github_url = ? "
                + "WHERE project_id = ? AND student_id = ? AND status = 'PENDING'";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, domainId);
            ps.setString(2, title);
            ps.setString(3, description);
            ps.setString(4, demoUrl);
            ps.setString(5, githubUrl);
            ps.setInt(6, projectId);
            ps.setInt(7, studentId);
            return ps.executeUpdate() == 1;
        }
    }
}
