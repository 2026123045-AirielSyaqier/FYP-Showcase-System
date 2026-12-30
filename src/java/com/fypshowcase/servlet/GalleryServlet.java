package com.fypshowcase.servlet;

import com.fypshowcase.dao.GalleryDAO;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "GalleryServlet", urlPatterns = {"/gallery"})
public class GalleryServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String q = clean(request.getParameter("q"));
        String domain = clean(request.getParameter("domain"));

        GalleryDAO dao = new GalleryDAO();
        try {
            request.setAttribute("projects", dao.search(q, domain));
            request.setAttribute("domains", dao.findDomainNames());
            try (java.sql.Connection con = com.fypshowcase.util.DBConnection.getConnection()) {
                request.setAttribute("domainList", com.fypshowcase.dao.DashboardExtras.rows(con,
                        "SELECT domain_name, description FROM tech_domain ORDER BY domain_id"));
            }
        } catch (SQLException e) {
            throw new ServletException("Could not load the gallery", e);
        }
        request.setAttribute("q", q);
        request.setAttribute("domain", domain);
        request.getRequestDispatcher("/WEB-INF/gallery.jsp").forward(request, response);
    }
        private String clean(String value) {
            return value == null ? "" : value.trim();
        }
}

