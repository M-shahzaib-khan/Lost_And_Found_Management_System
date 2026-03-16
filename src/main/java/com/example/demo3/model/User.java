package com.example.demo3.model;

import java.time.LocalDateTime;

/**
 * User model representing a registered user in TraceIT.
 */
public class User {

    public enum Role { STUDENT, ADMIN }

    private int           id;
    private String        fullName;
    private String        studentId;
    private String        email;
    private String        password;   // bcrypt hash — never plain text
    private Role          role;
    private boolean       isActive;
    private LocalDateTime createdAt;

    // ── Constructors ──────────────────────────────────────────────────────────

    public User() {}

    public User(String fullName, String studentId, String email, String password) {
        this.fullName  = fullName;
        this.studentId = studentId;
        this.email     = email;
        this.password  = password;
        this.role      = Role.STUDENT;
        this.isActive  = true;
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public int getId()                       { return id; }
    public void setId(int id)               { this.id = id; }

    public String getFullName()             { return fullName; }
    public void setFullName(String n)       { this.fullName = n; }

    public String getStudentId()            { return studentId; }
    public void setStudentId(String s)      { this.studentId = s; }

    public String getEmail()                { return email; }
    public void setEmail(String e)          { this.email = e; }

    public String getPassword()             { return password; }
    public void setPassword(String p)       { this.password = p; }

    public Role getRole()                   { return role; }
    public void setRole(Role r)             { this.role = r; }

    public boolean isActive()               { return isActive; }
    public void setActive(boolean a)        { this.isActive = a; }

    public LocalDateTime getCreatedAt()     { return createdAt; }
    public void setCreatedAt(LocalDateTime d) { this.createdAt = d; }

    @Override
    public String toString() {
        return "User{id=" + id + ", name='" + fullName + "', email='" + email + "', role=" + role + "}";
    }
}

