package com.fypshowcase.servlet;

import com.fypshowcase.dao.GradeDAO;
import com.fypshowcase.dao.ProjectDAO;
import com.fypshowcase.model.Project;
import com.fypshowcase.util.ScoreCalculator;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Lecturer grading.
 * GET  /lecturer/grade        - list of all projects with this lecturer's score
 * GET  /lecturer/grade?id=N   - grading form for one project
 * POST /lecturer/grade        - action=save (insert or update own grade) or action=delete
 */
@WebServlet(name = "GradeServlet", urlPatterns = {"/lecturer/grade"})
public class GradeServlet extends HttpServlet {

    private final ProjectDAO projectDao = new ProjectDAO();
    private final GradeDAO gradeDao = new GradeDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer lecturerId = lecturerId(request);
        if (lecturerId == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        moveFlash(request);

        String idText = request.getParameter("id");
        try {
            if (idText == null) {
                request.setAttribute("projects", projectDao.findAllForLecturer(lecturerId));
                request.getRequestDispatcher("/WEB-INF/lecturers/grade-list.jsp").forward(request, response);
                return;
            }
            Integer projectId = ProjectDetailServlet.parseId(idText);
            Project project = projectId == null ? null : projectDao.findById(projectId);
            if (project == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            showForm(request, response, project, lecturerId);
        } catch (SQLException e) {
            throw new ServletException("Could not load the grading page", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        Integer lecturerId = lecturerId(request);
        if (lecturerId == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        Integer projectId = ProjectDetailServlet.parseId(request.getParameter("projectId"));
        try {
            Project project = projectId == null ? null : projectDao.findById(projectId);
            if (project == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            if ("delete".equals(request.getParameter("action"))) {
                boolean deleted = gradeDao.delete(projectId, lecturerId);
                setFlash(request, deleted ? "Your grade was deleted." : "You had no grade to delete.");
                response.sendRedirect(request.getContextPath() + "/lecturer/grade");
                return;
            }

            BigDecimal prototype = ScoreCalculator.parseScore(request.getParameter("prototypeScore"));
            BigDecimal report = ScoreCalculator.parseScore(request.getParameter("reportScore"));
            BigDecimal presentation = ScoreCalculator.parseScore(request.getParameter("presentationScore"));
            String comments = request.getParameter("comments");
            comments = comments == null ? "" : comments.trim();

            String error = null;
            if (prototype == null || report == null || presentation == null) {
                error = "Each score must be a number from 0 to 100, with up to 2 decimal places.";
            } else if (comments.length() > 1000) {
                error = "Keep the comments within 1000 characters.";
            }
            if (error != null) {
                request.setAttribute("error", error);
                showForm(request, response, project, lecturerId);
                return;
            }

            gradeDao.save(projectId, lecturerId, prototype, report, presentation, comments);
            setFlash(request, "Grade saved for \"" + project.getTitle() + "\". Final score: "
                    + ScoreCalculator.finalScore(prototype, report, presentation));
            response.sendRedirect(request.getContextPath() + "/lecturer/grade?id=" + projectId);
        } catch (SQLException e) {
            throw new ServletException("Could not save the grade", e);
        }
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response,
            Project project, int lecturerId) throws SQLException, ServletException, IOException {
        request.setAttribute("project", project);
        request.setAttribute("myGrade", gradeDao.find(project.getProjectId(), lecturerId));
        request.getRequestDispatcher("/WEB-INF/lecturers/grade.jsp").forward(request, response);
    }

    private Integer lecturerId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || !"LECTURER".equals(session.getAttribute("role"))) {
            return null;
        }
        return (Integer) session.getAttribute("userId");
    }

    /** A one-time message shown after a redirect (Post/Redirect/Get). */
    private void setFlash(HttpServletRequest request, String message) {
        request.getSession().setAttribute("gradeFlash", message);
    }

    private void moveFlash(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("gradeFlash") != null) {
            request.setAttribute("message", session.getAttribute("gradeFlash"));
            session.removeAttribute("gradeFlash");
        }
    }
}
