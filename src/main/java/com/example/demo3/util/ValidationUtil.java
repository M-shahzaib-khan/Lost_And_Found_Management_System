package com.example.demo3.util;


/**
 * ValidationUtil - validates user input fields before DB operations.
 */
public class ValidationUtil {

    /**
     * Validates email format using a standard regex.
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.isBlank()) return false;
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    /**
     * Validates that a field is not null or blank.
     */
    public static boolean isNotBlank(String value) {
        return value != null && !value.isBlank();
    }

    /**
     * Validates student ID format (digits, letters, hyphens, min 4 chars).
     */
    public static boolean isValidStudentId(String studentId) {
        if (studentId == null || studentId.isBlank()) return false;
        return studentId.matches("^[A-Za-z0-9\\-]{4,20}$");
    }

    /**
     * Validates full name (only letters and spaces, 2-100 chars).
     */
    public static boolean isValidName(String name) {
        if (name == null || name.isBlank()) return false;
        return name.matches("^[A-Za-z ]{2,100}$");
    }
}
