package com.fypshowcase.dao;

import com.fypshowcase.model.Grade;
import com.fypshowcase.util.DBConnection;
import com.fypshowcase.util.ScoreCalculator;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** GRADE table. Each lecturer has at most one grade per project (UNIQUE project_id, lecturer_id). */
public class GradeDAO {

    private static final String SELECT_GRADE
            = "SELECT g.grade_id, g.project_id, g.lecturer_id, g.prototype_score, g.report_score, "
            + "g.presentation_score, g.final_score, g.comments, g.graded_at, u.full_name "
            + "FROM grade g JOIN app_user u ON g.lecturer_id = u.user_id ";

    public List<Grade> findByProject(int projectId) throws SQLException {
        String sql = SELECT_GRADE + "WHERE g.project_id = ? ORDER BY g.graded_at, g.grade_id";
        List<Grade> grades = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    grades.add(read(rs));
                }
            }
        }
        return grades;
    }

    /** This lecturer's grade for the project, or null if they have not graded it. */
    public Grade find(int projectId, int lecturerId) throws SQLException {
        String sql = SELECT_GRADE + "WHERE g.project_id = ? AND g.lecturer_id = ?";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            ps.setInt(2, lecturerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? read(rs) : null;
            }
        }
    }

    /**
     * Saves the lecturer's marks. Updates their existing grade, or inserts one if they
     * have none yet (Derby 10.10 has no MERGE). final_score is always calculated here.
     */
    public void save(int projectId, int lecturerId, BigDecimal prototype, BigDecimal report,
            BigDecimal presentation, String comments) throws SQLException {
        BigDecimal finalScore = ScoreCalculator.finalScore(prototype, report, presentation);
        String update = "UPDATE grade SET prototype_score = ?, report_score = ?, presentation_score = ?, "
                + "final_score = ?, comments = ?, graded_at = CURRENT_TIMESTAMP "
                + "WHERE project_id = ? AND lecturer_id = ?";
        String insert = "INSERT INTO grade (prototype_score, report_score, presentation_score, "
                + "final_score, comments, project_id, lecturer_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection()) {
            int changed;
            try (PreparedStatement ps = con.prepareStatement(update)) {
                bind(ps, projectId, lecturerId, prototype, report, presentation, finalScore, comments);
                changed = ps.executeUpdate();
            }
            if (changed == 0) {
                try (PreparedStatement ps = con.prepareStatement(insert)) {
                    bind(ps, projectId, lecturerId, prototype, report, presentation, finalScore, comments);
                    ps.executeUpdate();
                }
            }
        }
    }

    /** A lecturer can only delete their own grade. */
    public boolean delete(int projectId, int lecturerId) throws SQLException {
        String sql = "DELETE FROM grade WHERE project_id = ? AND lecturer_id = ?";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            ps.setInt(2, lecturerId);
            return ps.executeUpdate() > 0;
        }
    }

    /** The project's final FYP score: the average of all lecturers' final scores, or null if ungraded. */
    public static BigDecimal average(List<Grade> grades) {
        if (grades.isEmpty()) {
            return null;
        }
        BigDecimal total = BigDecimal.ZERO;
        for (Grade g : grades) {
            total = total.add(g.getFinalScore());
        }
        return total.divide(new BigDecimal(grades.size()), 2, RoundingMode.HALF_UP);
    }

    private void bind(PreparedStatement ps, int projectId, int lecturerId, BigDecimal prototype,
            BigDecimal report, BigDecimal presentation, BigDecimal finalScore, String comments)
            throws SQLException {
        ps.setBigDecimal(1, prototype);
        ps.setBigDecimal(2, report);
        ps.setBigDecimal(3, presentation);
        ps.setBigDecimal(4, finalScore);
        ps.setString(5, comments.isEmpty() ? null : comments);
        ps.setInt(6, projectId);
        ps.setInt(7, lecturerId);
    }

    private Grade read(ResultSet rs) throws SQLException {
        Grade g = new Grade();
        g.setGradeId(rs.getInt("grade_id"));
        g.setProjectId(rs.getInt("project_id"));
        g.setLecturerId(rs.getInt("lecturer_id"));
        g.setLecturerName(rs.getString("full_name"));
        g.setPrototypeScore(rs.getBigDecimal("prototype_score"));
        g.setReportScore(rs.getBigDecimal("report_score"));
        g.setPresentationScore(rs.getBigDecimal("presentation_score"));
        g.setFinalScore(rs.getBigDecimal("final_score"));
        g.setComments(rs.getString("comments"));
        g.setGradedAt(rs.getTimestamp("graded_at"));
        return g;
    }
}
