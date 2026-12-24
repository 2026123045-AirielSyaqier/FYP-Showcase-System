package com.fypshowcase.servlet;

import com.fypshowcase.dao.GalleryDAO;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "HomeServlet", urlPatterns = {"/home"})
public class HomeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        GalleryDAO dao = new GalleryDAO();
        try {
            request.setAttribute("stats", dao.findHomeStats());
            request.setAttribute("featured", dao.findMostViewed());
            request.setAttribute("domains", dao.findDomainNames());
        } catch (SQLException e) {
            throw new ServletException("Could not load the home page", e);
        }
        request.getRequestDispatcher("/WEB-INF/home.jsp").forward(request, response);
    }
}
