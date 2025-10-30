package com.yakir.orderstream.orders.api.services;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class AuthService {

    private final PasswordEncoder passwordEncoder;

    // Default constructor: use a BCryptPasswordEncoder with default strength
    public AuthService() {
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    // Constructor for injection (e.g., tests or configuration)
    public AuthService(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = Objects.requireNonNull(passwordEncoder, "passwordEncoder");
    }

    /**
     * Hash the raw password using BCrypt. Throws IllegalArgumentException for null/empty input.
     */
    public String hashPassword(String password){
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("password must not be null or empty");
        }
        return passwordEncoder.encode(password);
    }

    /**
     * Compare a raw password against a hashed password (BCrypt). Returns false for nulls.
     */
    public boolean comparePassword(String password, String hashPassword){
        if (password == null || hashPassword == null) {
            return false;
        }
        return passwordEncoder.matches(password, hashPassword);
    }

    public String createJwt(String userId){

    }

    public String decodeJwt(String jwt){

    }
}
