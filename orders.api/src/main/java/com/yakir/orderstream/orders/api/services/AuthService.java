package com.yakir.orderstream.orders.api.services;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Objects;

@Service
public class AuthService {

    private final PasswordEncoder passwordEncoder;
    private final SecretKey secretKey;
    private final long expirationTime;

    @Autowired
    public AuthService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration}") long expirationTime
    ) {
        this.passwordEncoder = new BCryptPasswordEncoder();
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationTime = expirationTime;
    }

    // Constructor for injection (e.g., tests or configuration)

    public AuthService(PasswordEncoder passwordEncoder, SecretKey secretKey, long expirationTime) {
        this.passwordEncoder = Objects.requireNonNull(passwordEncoder, "passwordEncoder");
        this.secretKey = Objects.requireNonNull(secretKey, "secretKey");
        this.expirationTime = expirationTime;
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

    /**
     * Create a JWT token containing the userId as subject.
     * @param userId the user ID to encode in the token
     * @return the JWT token string
     */
    public String createJwt(String userId){
        if (userId == null || userId.isEmpty()) {
            throw new IllegalArgumentException("userId must not be null or empty");
        }

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expirationTime);

        return Jwts.builder()
                .setSubject(userId)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(secretKey)
                .compact();
    }

    /**
     * Decode a JWT token and extract the userId from the subject claim.
     * @param jwt the JWT token string
     * @return the userId extracted from the token
     * @throws io.jsonwebtoken.JwtException if the token is invalid or expired
     */
    public String decodeJwt(String jwt){
        if (jwt == null || jwt.isEmpty()) {
            throw new IllegalArgumentException("jwt must not be null or empty");
        }

        // Use the parserBuilder/setSigningKey API for jjwt 0.12.x
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(jwt)
                .getBody();

        return claims.getSubject();
    }
}
