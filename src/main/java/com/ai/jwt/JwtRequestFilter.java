package com.ai.jwt;

import java.io.IOException;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class JwtRequestFilter extends OncePerRequestFilter {

  private static final Logger logger = LoggerFactory.getLogger(JwtRequestFilter.class);

  @Autowired
  private JwtUtil jwtTokenUtil;

  @Autowired
  private UserDetailsService userDetailsService;

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    // Extract the Authorization header
    String authorizationHeader = request.getHeader("Authorization");
    logger.info("Authorization Header: {}", authorizationHeader);

    String username = null;
    String jwt = null;

    // Check if the Authorization header contains a Bearer token
    if (StringUtils.hasText(authorizationHeader) && authorizationHeader.startsWith("Bearer ")) {
      jwt = authorizationHeader.substring(7); // Extract the token
      logger.info("Extracted JWT: {}", jwt);
      username = jwtTokenUtil.extractUsername(jwt); // Extract username from the token
      logger.info("Extracted Username: {}", username);
    }

    // Validate the token and set the authentication context
    if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
      UserDetails userDetails = userDetailsService.loadUserByUsername(username);
      logger.info("Loaded UserDetails: {}", userDetails.getUsername());

      if (jwtTokenUtil.validateToken(jwt, userDetails)) {
        logger.info("JWT is valid. Setting authentication context.");
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(userDetails,
            null, userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);
      } else {
        logger.warn("JWT validation failed.");
      }
    } else {
      logger.warn("Username is null or authentication context is already set.");
    }

    // Continue the filter chain
    filterChain.doFilter(request, response);
  }
}
