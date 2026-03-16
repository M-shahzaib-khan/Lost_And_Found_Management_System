package com.example.demo3.model;

import java.time.LocalDateTime;

/**
 * PasswordResetToken - represents a single-use time-limited reset token.
 */
public class PasswordResetToken {

    private int           id;
    private int           userId;
    private String        token;
    private LocalDateTime expiresAt;
    private boolean       used;
    private LocalDateTime createdAt;

    public PasswordResetToken() {}

    public PasswordResetToken(int userId, String token, LocalDateTime expiresAt) {
        this.userId    = userId;
        this.token     = token;
        this.expiresAt = expiresAt;
        this.used      = false;
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }

    public boolean isValid() {
        return !used && !isExpired();
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public int getId()                          { return id; }
    public void setId(int id)                  { this.id = id; }

    public int getUserId()                      { return userId; }
    public void setUserId(int uid)             { this.userId = uid; }

    public String getToken()                    { return token; }
    public void setToken(String t)             { this.token = t; }

    public LocalDateTime getExpiresAt()         { return expiresAt; }
    public void setExpiresAt(LocalDateTime e)  { this.expiresAt = e; }

    public boolean isUsed()                     { return used; }
    public void setUsed(boolean u)             { this.used = u; }

    public LocalDateTime getCreatedAt()         { return createdAt; }
    public void setCreatedAt(LocalDateTime d)  { this.createdAt = d; }
}

