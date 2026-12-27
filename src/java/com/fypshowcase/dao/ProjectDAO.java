package com.fypshowcase.dao;

import com.fypshowcase.model.Project;
import com.fypshowcase.util.DBConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Queries for the project detail page and the lecturer's grading list. */
public class ProjectDAO {

    /** One project with its domain and student name, or null if the id does not exist. */
    public Project findById(int projectId) throws SQLException {
        String sql = "SELECT p.project_id, p.student_id, p.domain_id, p.title, p.description, "
                + "p.demo_url, p.github_url, p.status, p.view_count, p.created_at, "
                + "d.domain_name, u.full_name "
                + "FROM project p "
                + "JOIN tech_domain d ON p.domain_id = d.domain_id "
                + "JOIN app_user u ON p.student_id = u.user_id "
                + "WHERE p.project_id = ?";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Project p = new Project();
                p.setProjectId(rs.getInt("project_id"));
                p.setStudentId(rs.getInt("student_id"));
                p.setDomainId(rs.getInt("domain_id"));
                p.setTitle(rs.getString("title"));
                p.setDescription(rs.getString("description"));
                p.setDemoUrl(rs.getString("demo_url"));
                p.setGithubUrl(rs.getString("github_url"));
                p.setStatus(rs.getString("status"));
                p.setViewCount(rs.getInt("view_count"));
                p.setCreatedAt(rs.getTimestamp("created_at"));
                p.setDomainName(rs.getString("domain_name"));
                p.setFullName(rs.getString("full_name"));
                return p;
            }
        }
    }

    public void incrementViewCount(int projectId) throws SQLException {
        String sql = "UPDATE project SET view_count = view_count + 1 WHERE project_id = ?";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            ps.executeUpdate();
        }
    }

    /**
     * Every project for the lecturer's grading list. finalScore holds this lecturer's
     * own final score, or -1 if they have not graded it yet (same rule as the admin page).
     */
    public List<Project> findAllForLecturer(int lecturerId) throws SQLException {
        String sql = "SELECT p.project_id, p.title, p.status, d.domain_name, u.full_name, g.final_score "
                + "FROM project p "
                + "JOIN tech_domain d ON p.domain_id = d.domain_id "
                + "JOIN app_user u ON p.student_id = u.user_id "
                + "LEFT JOIN grade g ON g.project_id = p.project_id AND g.lecturer_id = ? "
                + "ORDER BY p.project_id";
        List<Project> projects = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, lecturerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Project p = new Project();
                    p.setProjectId(rs.getInt("project_id"));
                    p.setTitle(rs.getString("title"));
                    p.setStatus(rs.getString("status"));
                    p.setDomainName(rs.getString("domain_name"));
                    p.setFullName(rs.getString("full_name"));
                    BigDecimal score = rs.getBigDecimal("final_score");
                    p.setFinalScore(score == null ? -1 : score.doubleValue());
                    projects.add(p);
                }
            }
        }
        return projects;
    }
}
