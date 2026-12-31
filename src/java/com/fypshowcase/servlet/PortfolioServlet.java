package com.fypshowcase.servlet;

import com.fypshowcase.dao.PortfolioDAO;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;

@WebServlet(name = "PortfolioServlet", urlPatterns = {"/student/portfolio"})
@MultipartConfig(maxFileSize = 10 * 1024 * 1024)
public class PortfolioServlet extends HttpServlet {

    private static final Path UPLOADS = Paths.get(System.getProperty("user.home"), "fyp-uploads");

    private final PortfolioDAO dao = new PortfolioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer studentId = studentId(request);
        if (studentId == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        show(request, response, studentId);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        Integer studentId = studentId(request);
        if (studentId == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        try {
            if ("delete".equals(request.getParameter("action"))) {
                int projectId = Integer.parseInt(request.getParameter("projectId"));
                if (dao.deletePending(projectId, studentId)) {
                    Files.deleteIfExists(UPLOADS.resolve(projectId + ".pdf"));
                    Files.deleteIfExists(UPLOADS.resolve(projectId + ".img"));
                    request.getSession().setAttribute("flash", "Project deleted.");
                }
            } else {
                Part file = request.getPart("report");
                boolean hasFile = file != null && file.getSize() > 0;
                String title = text(request, "title");
                String description = text(request, "description");
                String demoUrl = text(request, "demoUrl");
                String githubUrl = text(request, "githubUrl");

                String error = null;
                if (title.isEmpty() || title.length() > 150) {
                    error = "Enter a title of up to 150 characters.";
                } else if (description.length() > 2000) {
                    error = "Keep the description within 2000 characters.";
                } else if (!validUrl(demoUrl) || !validUrl(githubUrl)) {
                    error = "Links must start with http:// or https:// and be under 256 characters.";
                } else if (hasFile && !file.getSubmittedFileName().toLowerCase().endsWith(".pdf")) {
                    error = "The report must be a PDF file.";
                }
                
                Part cover = request.getPart("cover");
                boolean hasCover = cover != null && cover.getSize() > 0;
                if (error == null && hasCover) {
                    try (InputStream in = cover.getInputStream()) {
                        if (cover.getSize() > 2 * 1024 * 1024
                                || !cover.getSubmittedFileName().toLowerCase().matches(".*\\.(png|jpe?g)")
                                || javax.imageio.ImageIO.read(in) == null) {
                            error = "The cover must be a JPG or PNG image up to 2 MB.";
                        }
                    }
                }
                
                if (error != null) {
                    request.setAttribute("error", error);
                    show(request, response, studentId);
                    return;
                }

                int domainId = Integer.parseInt(request.getParameter("domainId"));
                Integer editId = ProjectDetailServlet.parseId(request.getParameter("editId"));
                int projectId;
                if (editId == null) {
                    projectId = dao.create(studentId, domainId, title, description, demoUrl, githubUrl);
                } else if (dao.updatePending(editId, studentId, domainId, title, description, demoUrl, githubUrl)) {
                    projectId = editId;
                } else {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                request.getSession().setAttribute("flash", editId == null ? "Project submitted." : "Project updated.");
                if (hasCover) {
                    Files.createDirectories(UPLOADS);
                    try (InputStream in = cover.getInputStream()) {
                        Files.copy(in, UPLOADS.resolve(projectId + ".img"), StandardCopyOption.REPLACE_EXISTING);
                    }
                }
                
                if (hasFile) {
                    Files.createDirectories(UPLOADS);
                    try (InputStream in = file.getInputStream()) {
                        Files.copy(in, UPLOADS.resolve(projectId + ".pdf"),
                                StandardCopyOption.REPLACE_EXISTING);
                    }
                }
            }
        } catch (SQLException e) {
            throw new ServletException("Could not update the portfolio", e);
        }
        response.sendRedirect(request.getContextPath() + "/student/portfolio");
    }

    private void show(HttpServletRequest request, HttpServletResponse response, int studentId)
            throws ServletException, IOException {
        try {
            Integer editId = ProjectDetailServlet.parseId(request.getParameter(
                    "GET".equals(request.getMethod()) ? "edit" : "editId"));
            if (editId != null) {
                Object edit = dao.findPending(editId, studentId);
                request.setAttribute("edit", edit);
                request.setAttribute("hasReport", edit != null && Files.exists(UPLOADS.resolve(editId + ".pdf")));
            }
            request.setAttribute("domains", dao.findDomains());
            request.setAttribute("projects", dao.findByStudent(studentId));
        } catch (SQLException e) {
            throw new ServletException("Could not load the portfolio", e);
        }
        request.getRequestDispatcher("/WEB-INF/portfolio.jsp").forward(request, response);
    }

    private Integer studentId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || !"STUDENT".equals(session.getAttribute("role"))) {
            return null;
        }
        return (Integer) session.getAttribute("userId");
    }

    private String text(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value.trim();
    }

    private boolean validUrl(String url) {
        return url.isEmpty() || (url.length() <= 255 && url.matches("(?i)https?://.+"));
    }
}