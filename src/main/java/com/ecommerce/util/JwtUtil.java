package com.ecommerce.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.SecretKey;
import java.util.Date;

public class JwtUtil {

    private static final Logger logger = LoggerFactory.getLogger(JwtUtil.class);

    // Secret key — لازم تكون 256 bit على الأقل
    private static final String SECRET    = "ecommerce_super_secret_key_12345678";
    private static final long   EXPIRE_MS = 24 * 60 * 60 * 1000L; // 24 ساعة

    private static final SecretKey KEY = Keys.hmacShaKeyFor(SECRET.getBytes());

    private JwtUtil() {}

    // إنشاء Token
    public static String generateToken(int userId, String email, String role) {
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("email", email)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + EXPIRE_MS))
                .signWith(KEY)
                .compact();
    }

    // التحقق من Token وإرجاع الـ Claims
    public static Claims validateToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(KEY)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException e) {
            logger.warn("Token غير صالح: {}", e.getMessage());
            return null;
        }
    }

    // جلب userId من التوكن
    public static int getUserId(String token) {
        Claims claims = validateToken(token);
        if (claims == null) return -1;
        return Integer.parseInt(claims.getSubject());
    }

    // جلب role من التوكن
    public static String getRole(String token) {
        Claims claims = validateToken(token);
        if (claims == null) return null;
        return claims.get("role", String.class);
    }

    // هل التوكن صالح؟
    public static boolean isValid(String token) {
        return validateToken(token) != null;
    }
}