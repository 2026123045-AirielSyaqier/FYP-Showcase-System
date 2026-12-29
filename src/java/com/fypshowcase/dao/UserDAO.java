package com.fypshowcase.dao;

import com.fypshowcase.util.DBConnection;
import com.fypshowcase.util.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class UserDAO {

    /** Returns userId, fullName and role, or null if the email or password is wrong. */
    public Map<String, Object> login(String email, String password) throws SQLException {
        String sql = "SELECT user_id, full_name, role, password FROM app_user WHERE LOWER(email) = ?";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email.toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || !PasswordUtil.matches(password, rs.getString("password"))) {
                    return null;
                }
                Map<String, Object> user = new LinkedHashMap<>();
                user.put("userId", rs.getInt("user_id"));
                user.put("fullName", rs.getString("full_name"));
                user.put("role", rs.getString("role"));

                // Replace a plain-text password with a hash after a successful login.
                if (!PasswordUtil.isHashed(rs.getString("password"))) {
                    try (PreparedStatement update = con.prepareStatement(
                            "UPDATE app_user SET password = ? WHERE user_id = ?")) {
                        update.setString(1, PasswordUtil.hash(password));
                        update.setInt(2, rs.getInt("user_id"));
                        update.executeUpdate();
                    }
                }
                return user;
            }
        }
    }
}