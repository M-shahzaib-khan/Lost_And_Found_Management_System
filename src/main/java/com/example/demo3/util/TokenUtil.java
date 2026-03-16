package com.example.demo3.util;


import java.util.UUID;

/**
 * TokenUtil - generates secure random tokens for password reset.
 */
public class TokenUtil {

    /**
     * Generates a random UUID-based token string.
     */
    public static String generateToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}

