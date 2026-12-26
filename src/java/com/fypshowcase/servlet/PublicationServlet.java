/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.fypshowcase.servlet;

import com.fypshowcase.model.Project;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 *
 * @author User
 */
@WebServlet(name = "PublicationServlet", urlPatterns = {"/admin/publication"})
public class PublicationServlet extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            /* TODO output your page here. You may use following sample code. */
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Servlet PublicationServlet</title>");            
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet PublicationServlet at " + request.getContextPath() + "</h1>");
            out.println("</body>");
            out.println("</html>");
        }
    }

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String sql = "SELECT p.project_id, p.title, u.full_name, g.final_score, p.status " + "FROM project p " + "JOIN app_user u ON p.student_id = u.user_id " + "LEFT JOIN grade g ON p.project_id = g.project_id";
        
        
        ArrayList<Project> projectList = new ArrayList<>();
                    try {
                        Connection conn = DriverManager.getConnection("jdbc:derby://localhost:1527/fypshowcase", "app", "app");
                        PreparedStatement ps = conn.prepareStatement(sql);
                        ResultSet rs = ps.executeQuery();
                        
                        while (rs.next()){
                            
                            Project p = new Project();
                            
                            p.setProjectId(rs.getInt("project_id"));
                            p.setTitle(rs.getString("title"));
                            p.setFullName(rs.getString("full_name"));
                            p.setFinalScore(rs.getDouble("final_score"));
                            p.setStatus(rs.getString("status"));
                            projectList.add(p);
                            
                        }
                    } catch (SQLException ex) {
                        Logger.getLogger(PublicationServlet.class.getName()).log(Level.SEVERE, null, ex);
                    }
        request.setAttribute("projects", projectList);
        request.getRequestDispatcher("/WEB-INF/admins/publication.jsp").forward(request, response);
    }
    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
                String action = request.getParameter("action");
                String projectId = request.getParameter("projectId");
                String status = request.getParameter("status");
                
                
                //if action = "update", update the status to updated 
                if ("update".equals(action)){
                    int id = Integer.parseInt(projectId);
                    
                    //connect to derby
                    String sql = "UPDATE PROJECT SET status = ? WHERE project_id = ?";
                    try {
                        Connection conn = DriverManager.getConnection("jdbc:derby://localhost:1527/fypshowcase", "app", "app");
                        PreparedStatement ps = conn.prepareStatement(sql);
                        
                        ps.setString(1, status);
                        ps.setInt(2, id);
                        ps.executeUpdate();
                    } catch (SQLException ex) {
                        Logger.getLogger(PublicationServlet.class.getName()).log(Level.SEVERE, null, ex);
                    }
                    
                }
                
                //if action = delete
                else if ("delete".equals(action)){
                    int id = Integer.parseInt(projectId);
                    
                    String sql = "DELETE FROM project WHERE project_id = ?";
                    try {
                        Connection conn = DriverManager.getConnection("jdbc:derby://localhost:1527/fypshowcase", "app", "app");
                        PreparedStatement ps = conn.prepareStatement(sql);
                        
                        ps.setInt(1, id);
                        ps.executeUpdate();
                    } catch (SQLException ex) {
                        Logger.getLogger(PublicationServlet.class.getName()).log(Level.SEVERE, null, ex);
                    }
                }
                
                // testing database connection on console
                System.out.println("Action: " + action + " | Project ID: " + projectId + " | Status: " + status);
                
                response.sendRedirect(request.getContextPath() + "/admin/publication");
            }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
