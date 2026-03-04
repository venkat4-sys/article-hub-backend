package com.ai.jwt;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import java.util.function.Function;

import javax.crypto.SecretKey;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class JwtUtil {

  // Secret key for signing and validating JWT tokens. Loaded from application.properties
  @Value("${jwt.secret}")
  private String SECRET_KEY;

  // Token expiration time in milliseconds. Example: 10 hours.
  private static final long EXPIRATION_TIME = 1000 * 60 * 60 * 10;

  private static final Logger logger = LoggerFactory.getLogger(JwtUtil.class);

  private SecretKey getSigningKey() {
    return Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));
  }

  /**
   * Generate a JWT token for a given username and user ID with an expiration
   * time.
   *
   * @param username The user's username for which the token is created.
   * @param userId   The user's unique ID to include in the token.
   * @return The generated JWT token.
   */
  public String generateToken(String username, Integer userId) {

    return Jwts.builder()
        .setSubject(username) // ⭐ username stored here
        .claim("userId", userId)
        .setIssuedAt(new Date())
        .setExpiration(
            new Date(System.currentTimeMillis()
                + EXPIRATION_TIME))
        .signWith(getSigningKey(),
            SignatureAlgorithm.HS256)
        .compact();
  }

  /**
   * Validate a JWT token by checking its signature and expiration time.
   *
   * @param token       The JWT token to validate.
   * @param userDetails The UserDetails object containing the expected username.
   * @return true if the token is valid, false otherwise.
   */
  public boolean validateToken(String token, UserDetails userDetails) {
    logger.info("Validating token: {}", token);
    final String username = extractUsername(token);
    boolean isValid = username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    logger.info("Token validation result: {}", isValid);
    return isValid;
  }

  /**
   * Extract the username (subject) from the JWT token.
   *
   * @param request The JWT token.
   * @return The username contained in the token.
   */
  public String extractUsername(String token) {
    return extractClaim(token, Claims::getSubject);
  }

  /**
   * Extract the user ID from the JWT token.
   *
   * @param request The HTTP servlet request containing the Authorization header.
   * @return The user ID contained in the token.
   */
  public Integer extractUserId(HttpServletRequest request) {
    try {
      // Extract the token from the Authorization header
      String authorizationHeader = request.getHeader("Authorization");
      if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
        logger.warn("Authorization header is missing or does not contain a Bearer token");
        return null;
      }

      String token = authorizationHeader.substring(7); // Remove "Bearer " prefix
      Integer userId = extractClaim(token,
          claims -> claims.get("userId", Integer.class));
      if (userId == null) {
        logger.warn("userId claim not found in token");
      }
      return userId;
    } catch (Exception e) {
      logger.error("Error extracting userId from token: {}", e.getMessage());
      return null;
    }
  }

  /**
   * Extract a specific claim from a JWT token.
   *
   * @param <T>           The type of the claim.
   * @param token         The JWT token.
   * @param claimResolver A function to define which claim to extract.
   * @return The extracted claim.
   */
  public <T> T extractClaim(String token, Function<Claims, T> claimResolver) {
    final Claims claims = extractAllClaims(token);
    return claimResolver.apply(claims);
  }

  /**
   * Extract all claims from the JWT token.
   *
   * @param token The JWT token.
   * @return The claims extracted from the token.
   */
  private Claims extractAllClaims(String token) {
    try {
      return Jwts.parserBuilder()
          .setSigningKey(getSigningKey()) // SAME KEY
          .build()
          .parseClaimsJws(token)
          .getBody();
    } catch (Exception e) {
      logger.error("Error extracting claims from token: {}", e.getMessage());
      throw e;
    }
  }

  /**
   * Check if a token is expired.
   *
   * @param token The JWT token to check.
   * @return true if the token is expired, false otherwise.
   */
  public boolean isTokenExpired(String token) {
    final Date expiration = extractClaim(token, Claims::getExpiration);
    return expiration.before(new Date());
  }
}
