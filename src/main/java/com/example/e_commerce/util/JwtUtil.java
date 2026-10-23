package com.example.e_commerce.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.function.Function;

/**
 * Senior Dev Note:
 * This is a utility class. Notice the @Component annotation? 
 * That tells Spring to manage this class as a Singleton Bean so we can inject it anywhere.
 * We NEVER hardcode the secret key in the code. It should come from application.properties.
 */
@Component
public class JwtUtil {

    // This pulls the secret key from your application.properties file.
    // It must be at least 32 characters long for HS256 algorithm.
    @Value("${jwt.secret}")
    private String secretKey;

    // The expiration time (e.g., 24 hours in milliseconds)
    @Value("${jwt.expiration}")
    private long jwtExpiration;

    /**
     * Converts our string secret into a cryptographic Key object that JJWT needs.
     */
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes());
    }

    /**
     * Extracts the username (which is usually stored in the 'subject' claim) from the token.
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Generic method to extract any claim (like expiration date, roles, etc.) from the token.
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Parses the token and verifies the signature. 
     * If the signature is invalid or the token is tampered with, this will throw an Exception!
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Creates a new JWT token for a specific username.
     */
    public String generateToken(String username) {
        return Jwts.builder()
                .subject(username)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(getSigningKey(), Jwts.SIG.HS256)
                .compact();
    }

    /**
     * Validates if the token belongs to the given user and is not expired.
     */
    public boolean isTokenValid(String token, String username) {
        final String extractedUsername = extractUsername(token);
        return (extractedUsername.equals(username)) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
}
