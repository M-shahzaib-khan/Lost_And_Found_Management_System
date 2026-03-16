package com.example.demo3.dao;


import com.example.demo3.config.DatabaseConfig;
import com.example.demo3.model.PasswordResetToken;

import java.sql.*;
import java.time.LocalDateTime;

/**
 * PasswordResetTokenDAO - manages password reset token persistence.
 */
public class PasswordResetTokenDAO {

    /**
     * Saves a new reset token to the database.
     */
    public boolean saveToken(PasswordResetToken token) {
        String sql = "INSERT INTO password_reset_tokens (user_id, token, expires_at) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, token.getUserId());
            ps.setString(2, token.getToken());
            ps.setTimestamp(3, Timestamp.valueOf(token.getExpiresAt()));

            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) token.setId(keys.getInt(1));
                return true;
            }
        } catch (SQLException e) {
            System.err.println("[TokenDAO] saveToken error: " + e.getMessage());
        }
        return false;
    }

    /**
     * Finds a valid (unused, non-expired) token by its string value.
     */
    public PasswordResetToken findValidToken(String tokenStr) {
        String sql = "SELECT * FROM password_reset_tokens WHERE token = ? AND used = FALSE AND expires_at > NOW()";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tokenStr);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);

        } catch (SQLException e) {
            System.err.println("[TokenDAO] findValidToken error: " + e.getMessage());
        }
        return null;
    }

    /**
     * Marks a token as used after password reset.
     */
    public boolean markTokenUsed(int tokenId) {
        String sql = "UPDATE password_reset_tokens SET used = TRUE WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, tokenId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[TokenDAO] markTokenUsed error: " + e.getMessage());
        }
        return false;
    }

    /**
     * Invalidates all existing tokens for a user (cleanup before issuing new one).
     */
    public void invalidateAllForUser(int userId) {
        String sql = "UPDATE password_reset_tokens SET used = TRUE WHERE user_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[TokenDAO] invalidateAllForUser error: " + e.getMessage());
        }
    }

    private PasswordResetToken mapRow(ResultSet rs) throws SQLException {
        PasswordResetToken t = new PasswordResetToken();
        t.setId(rs.getInt("id"));
        t.setUserId(rs.getInt("user_id"));
        t.setToken(rs.getString("token"));
        Timestamp exp = rs.getTimestamp("expires_at");
        if (exp != null) t.setExpiresAt(exp.toLocalDateTime());
        t.setUsed(rs.getBoolean("used"));
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) t.setCreatedAt(created.toLocalDateTime());
        return t;
    }
}

