package com.fypshowcase.dao;

import com.fypshowcase.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;

public class DashboardExtras {

    private static final String STATS = "SELECT "
            + "(SELECT COUNT(*) FROM project WHERE status = 'PENDING') AS pending, "
            + "(SELECT COUNT(*) FROM project WHERE status = 'PUBLISHED') AS published, "
            + "(SELECT COUNT(*) FROM project WHERE status = 'HIDDEN') AS hidden, "
            + "(SELECT COUNT(*) FROM app_user WHERE role = 'STUDENT') AS students, "
            + "(SELECT COUNT(*) FROM app_user WHERE role = 'LECTURER') AS lecturers, "
            + "(SELECT CAST(AVG(final_score) AS DECIMAL(5,2)) FROM grade) AS average "
            + "FROM SYSIBM.SYSDUMMY1";

    private static final String PENDING = "SELECT project_id, title FROM project "
            + "WHERE status = 'PENDING' ORDER BY created_at";

    private static final String UNGRADED = "SELECT p.project_id, p.title FROM project p "
            + "WHERE p.status = 'PUBLISHED' AND NOT EXISTS "
            + "(SELECT 1 FROM grade g WHERE g.project_id = p.project_id) ORDER BY p.title";

    private static final String LEADS = "SELECT ip.company_name, ip.contact_email, ip.industry_sector, p.project_id, p.title "
            + "FROM industry_engagement e "
            + "JOIN industry_partner ip ON e.partner_id = ip.partner_id "
            + "JOIN project p ON e.project_id = p.project_id "
            + "WHERE e.engagement_type = 'CONTACT' ORDER BY e.engaged_at DESC";

    private static final String TOP = "SELECT p.project_id, p.title, "
            + "CAST(AVG(g.final_score) AS DECIMAL(5,2)) AS score "
            + "FROM project p JOIN grade g ON p.project_id = g.project_id "
            + "WHERE p.status = 'PUBLISHED' GROUP BY p.project_id, p.title "
            + "ORDER BY score DESC FETCH FIRST 5 ROWS ONLY";

    private static final String RECENT = "SELECT 'Submitted: ' || title AS activity, created_at AS at_time "
            + "FROM project UNION ALL "
            + "SELECT ip.company_name || ' - ' || e.engagement_type || ': ' || p.title AS activity, e.engaged_at AS at_time "
            + "FROM industry_engagement e "
            + "JOIN industry_partner ip ON e.partner_id = ip.partner_id "
            + "JOIN project p ON e.project_id = p.project_id "
            + "ORDER BY 2 DESC FETCH FIRST 6 ROWS ONLY";

    public static void load(HttpServletRequest request) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            request.setAttribute("stats", rows(con, STATS).get(0));
            request.setAttribute("pendingList", rows(con, PENDING));
            request.setAttribute("ungradedList", rows(con, UNGRADED));
            request.setAttribute("leads", rows(con, LEADS));
            request.setAttribute("topScored", rows(con, TOP));
            request.setAttribute("recent", rows(con, RECENT));
        }
    }

    /** Each row becomes a map keyed by the lower-case column name. */
    public static List<Map<String, Object>> rows(Connection con, String sql) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            List<Map<String, Object>> list = new ArrayList<>();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                for (int i = 1; i <= rs.getMetaData().getColumnCount(); i++) {
                    row.put(rs.getMetaData().getColumnLabel(i).toLowerCase(), rs.getObject(i));
                }
                list.add(row);
            }
            return list;
        }
    }
}