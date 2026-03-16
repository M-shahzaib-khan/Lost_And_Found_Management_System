package com.example.demo3.util;


import com.example.demo3.model.User;

/**
 * SessionManager - singleton that holds the currently authenticated user.
 */
public class SessionManager {

    private static SessionManager instance;
    private User currentUser;

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) instance = new SessionManager();
        return instance;
    }

    public void login(User user) {
        this.currentUser = user;
        System.out.println("[Session] Logged in: " + user.getEmail());
    }

    public void logout() {
        System.out.println("[Session] Logged out: " + (currentUser != null ? currentUser.getEmail() : "none"));
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean isAdmin() {
        return isLoggedIn() && currentUser.getRole() == User.Role.ADMIN;
    }
}

