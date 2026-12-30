package com.fypshowcase.servlet;

import com.fypshowcase.dao.GradeDAO;
import com.fypshowcase.dao.ProjectDAO;
import com.fypshowcase.model.Grade;
import com.fypshowcase.model.Project;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * /project?id=N - full project page.
 * Guests and industry partners only see PUBLISHED projects. Lecturers and the admin see
 * every project; a student also sees their own unpublished ones.
 */
@WebServlet(name = "ProjectDetailServlet", urlPatterns = {"/project"})
public class ProjectDetailServlet extends HttpServlet {

    private static final String VIEWED = "viewedProjects";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer id = parseId(request.getParameter("id"));
        if (id == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        HttpSession session = request.getSession(false);
        String role = session == null ? null : (String) session.getAttribute("role");
        Integer userId = session == null ? null : (Integer) session.getAttribute("userId");

        ProjectDAO projectDao = new ProjectDAO();
        try {
            Project project = projectDao.findById(id);
            boolean isOwner = project != null && "STUDENT".equals(role)
                    && userId != null && userId == project.getStudentId();
            boolean isStaff = "LECTURER".equals(role) || "ADMIN".equals(role);

            if (project == null || (!"PUBLISHED".equals(project.getStatus()) && !isStaff && !isOwner)) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            if ("PUBLISHED".equals(project.getStatus()) && countFirstView(request, id)) {
                projectDao.incrementViewCount(id);
                project.setViewCount(project.getViewCount() + 1);
            }

            request.setAttribute("hasReport", new java.io.File(
                    System.getProperty("user.home") + "/fyp-uploads/" + id + ".pdf").exists());
            Object partner = request.getSession().getAttribute("partnerId");
            if (partner != null && "PUBLISHED".equals(project.getStatus())&& request.getSession().getAttribute("partnerViewed" + id) == null) {
                EngagementServlet.record((Integer) partner, id, "VIEW");
                request.getSession().setAttribute("partnerViewed" + id, true);
            }
            List<Grade> grades = new GradeDAO().findByProject(id);
            request.setAttribute("project", project);
            request.setAttribute("grades", grades);
            request.setAttribute("averageScore", GradeDAO.average(grades));
            // The mark breakdown and comments are for the student, lecturers and admin only.
            request.setAttribute("showBreakdown", isStaff || isOwner);
        } catch (SQLException e) {
            throw new ServletException("Could not load the project", e);
        }
        request.getRequestDispatcher("/WEB-INF/project.jsp").forward(request, response);
    }

    /** Counts one view per project per browser session, so refreshing does not inflate it. */
    @SuppressWarnings("unchecked")
    private boolean countFirstView(HttpServletRequest request, int projectId) {
        HttpSession session = request.getSession(true);
        Set<Integer> viewed = (Set<Integer>) session.getAttribute(VIEWED);
        if (viewed == null) {
            viewed = new HashSet<>();
            session.setAttribute(VIEWED, viewed);
        }
        return viewed.add(projectId);
    }

    static Integer parseId(String text) {
        try {
            int id = Integer.parseInt(text == null ? "" : text.trim());
            return id > 0 ? id : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
