package com.fypshowcase.dao;

import com.fypshowcase.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class UserDAO {

    public Map<String, Object> login(String email, String password) throws SQLException {
        String sql = "SELECT user_id, full_name, role FROM app_user "
                + "WHERE LOWER(email) = ? AND password = ?";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email.toLowerCase());
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Map<String, Object> user = new LinkedHashMap<>();
                user.put("userId", rs.getInt("user_id"));
                user.put("fullName", rs.getString("full_name"));
                user.put("role", rs.getString("role"));
                return user;
            }
        }
    }
}