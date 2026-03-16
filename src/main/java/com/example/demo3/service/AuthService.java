package com.example.demo3.service;


import com.example.demo3.dao.PasswordResetTokenDAO;
import com.example.demo3.dao.UserDAO;
import com.example.demo3.model.PasswordResetToken;
import com.example.demo3.model.User;
import com.example.demo3.util.PasswordUtil;
import com.example.demo3.util.SessionManager;
import com.example.demo3.util.TokenUtil;
import com.example.demo3.util.ValidationUtil;

import java.time.LocalDateTime;

/**
 * AuthService - handles all authentication business logic:
 * registration, login, password reset, account management.
 */
public class AuthService {

    private final UserDAO              userDAO  = new UserDAO();
    private final PasswordResetTokenDAO tokenDAO = new PasswordResetTokenDAO();

    // ── Registration ──────────────────────────────────────────────────────────

    public enum RegisterResult {
        SUCCESS,
        EMPTY_FIELDS,
        INVALID_NAME,
        INVALID_STUDENT_ID,
        INVALID_EMAIL,
        WEAK_PASSWORD,
        PASSWORDS_DONT_MATCH,
        EMAIL_TAKEN,
        STUDENT_ID_TAKEN,
        DB_ERROR
    }

    /**
     * Registers a new user after validating all inputs.
     */
    public RegisterResult register(String fullName, String studentId,
                                   String email, String password, String confirmPassword) {

        if (!ValidationUtil.isNotBlank(fullName)   ||
                !ValidationUtil.isNotBlank(studentId)  ||
                !ValidationUtil.isNotBlank(email)      ||
                !ValidationUtil.isNotBlank(password))      return RegisterResult.EMPTY_FIELDS;

        if (!ValidationUtil.isValidName(fullName))     return RegisterResult.INVALID_NAME;
        if (!ValidationUtil.isValidStudentId(studentId)) return RegisterResult.INVALID_STUDENT_ID;
        if (!ValidationUtil.isValidEmail(email))       return RegisterResult.INVALID_EMAIL;
        if (!PasswordUtil.isStrongPassword(password))  return RegisterResult.WEAK_PASSWORD;
        if (!password.equals(confirmPassword))         return RegisterResult.PASSWORDS_DONT_MATCH;

        if (userDAO.emailExists(email))                return RegisterResult.EMAIL_TAKEN;
        if (userDAO.studentIdExists(studentId))        return RegisterResult.STUDENT_ID_TAKEN;

        String hashed = PasswordUtil.hash(password);
        User user = new User(fullName.trim(), studentId.trim(), email.trim().toLowerCase(), hashed);

        return userDAO.createUser(user) ? RegisterResult.SUCCESS : RegisterResult.DB_ERROR;
    }

    // ── Login ─────────────────────────────────────────────────────────────────

    public enum LoginResult {
        SUCCESS,
        EMPTY_FIELDS,
        INVALID_EMAIL_FORMAT,
        USER_NOT_FOUND,
        WRONG_PASSWORD,
        ACCOUNT_INACTIVE
    }

    /**
     * Authenticates a user. On success, stores user in SessionManager.
     */
    public LoginResult login(String email, String password) {

        if (!ValidationUtil.isNotBlank(email) || !ValidationUtil.isNotBlank(password))
            return LoginResult.EMPTY_FIELDS;

        if (!ValidationUtil.isValidEmail(email))
            return LoginResult.INVALID_EMAIL_FORMAT;

        User user = userDAO.findByEmail(email.trim().toLowerCase());
        if (user == null)                          return LoginResult.USER_NOT_FOUND;
        if (!user.isActive())                      return LoginResult.ACCOUNT_INACTIVE;
        if (!PasswordUtil.verify(password, user.getPassword())) return LoginResult.WRONG_PASSWORD;

        SessionManager.getInstance().login(user);
        return LoginResult.SUCCESS;
    }

    // ── Password Reset ────────────────────────────────────────────────────────

    public enum ResetRequestResult {
        SUCCESS,
        EMPTY_EMAIL,
        INVALID_EMAIL_FORMAT,
        EMAIL_NOT_FOUND
    }

    /**
     * Generates a password reset token for the given email.
     * In a real deployment, this token would be emailed.
     * For Sprint 1, it is returned directly (email integration is Sprint 2).
     *
     * @return the generated token string (show to user or log for testing)
     */
    public String requestPasswordReset(String email) {
        if (!ValidationUtil.isNotBlank(email) || !ValidationUtil.isValidEmail(email)) return null;

        User user = userDAO.findByEmail(email.trim().toLowerCase());
        if (user == null) return null;

        // Invalidate any existing tokens for this user
        tokenDAO.invalidateAllForUser(user.getId());

        String tokenStr = TokenUtil.generateToken();
        LocalDateTime expiry = LocalDateTime.now().plusMinutes(30);
        PasswordResetToken token = new PasswordResetToken(user.getId(), tokenStr, expiry);

        tokenDAO.saveToken(token);
        System.out.println("[AuthService] Password reset token for " + email + ": " + tokenStr);
        return tokenStr;
    }

    public enum ResetPasswordResult {
        SUCCESS,
        INVALID_TOKEN,
        WEAK_PASSWORD,
        PASSWORDS_DONT_MATCH,
        DB_ERROR
    }

    /**
     * Resets the user's password using a valid reset token.
     */
    public ResetPasswordResult resetPassword(String tokenStr, String newPassword, String confirmPassword) {
        if (!newPassword.equals(confirmPassword))      return ResetPasswordResult.PASSWORDS_DONT_MATCH;
        if (!PasswordUtil.isStrongPassword(newPassword)) return ResetPasswordResult.WEAK_PASSWORD;

        PasswordResetToken token = tokenDAO.findValidToken(tokenStr);
        if (token == null)                             return ResetPasswordResult.INVALID_TOKEN;

        String hashed = PasswordUtil.hash(newPassword);
        boolean updated = userDAO.updatePassword(token.getUserId(), hashed);
        if (!updated)                                  return ResetPasswordResult.DB_ERROR;

        tokenDAO.markTokenUsed(token.getId());
        return ResetPasswordResult.SUCCESS;
    }

    // ── Admin Account Management ──────────────────────────────────────────────

    /**
     * Deactivates a user account (Admin only).
     */
    public boolean deactivateUser(int userId) {
        logAdminAction("DEACTIVATE_USER", userId);
        return userDAO.setUserActive(userId, false);
    }

    /**
     * Reactivates a user account (Admin only).
     */
    public boolean activateUser(int userId) {
        logAdminAction("ACTIVATE_USER", userId);
        return userDAO.setUserActive(userId, true);
    }

    /**
     * Permanently deletes a user (Admin only).
     */
    public boolean deleteUser(int userId) {
        logAdminAction("DELETE_USER", userId);
        return userDAO.deleteUser(userId);
    }

    private void logAdminAction(String action, int targetUserId) {
        User admin = SessionManager.getInstance().getCurrentUser();
        if (admin != null) {
            System.out.println("[AuditLog] Admin " + admin.getEmail() +
                    " performed: " + action + " on userId=" + targetUserId);
        }
    }
}
