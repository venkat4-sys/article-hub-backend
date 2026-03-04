package com.ai.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;

import com.ai.jwt.JwtAuthenticationEntryPoint;
import com.ai.jwt.JwtRequestFilter;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.List;

@EnableWebSecurity
@Configuration
public class WebsecurityConfig {

  @Autowired
  private JwtAuthenticationEntryPoint jwtAuthenticationEntrypoint;

  @Autowired
  private JwtRequestFilter jwtRequestFilter;

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
      throws Exception {
    return authenticationConfiguration.getAuthenticationManager();
  }

  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http.csrf(AbstractHttpConfigurer::disable)
        .authorizeHttpRequests(authz -> authz
            .requestMatchers("/api/authenticate").permitAll() // Allow access to /authenticate without authentication
            .anyRequest().authenticated() // Require authentication for all other requests
        )
        .exceptionHandling(exception -> exception.authenticationEntryPoint(jwtAuthenticationEntrypoint))
        .sessionManagement(session -> session.sessionCreationPolicy(
            org.springframework.security.config.http.SessionCreationPolicy.STATELESS))
        .cors(cors -> cors.configurationSource(corsConfigurationSource()))
        .headers(headers -> headers
            .defaultsDisabled()
            .frameOptions(frameOptions -> frameOptions.sameOrigin())
            .contentSecurityPolicy(csp -> csp.policyDirectives("default-src 'self' localhost "))
            .xssProtection(xss -> xss.disable())
            .contentTypeOptions(contentTypeOptions -> contentTypeOptions.disable())
            .httpStrictTransportSecurity(hsts -> hsts.maxAgeInSeconds(31536000)
                .includeSubDomains(true)
                .preload(true))
            .referrerPolicy(referrer -> referrer.policy(ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN)));

    http.addFilterBefore(jwtRequestFilter,
        org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class); // Use stateless
                                                                                                     // sessions

    return http.build();
  }

  @Bean
  public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(List.of("http://localhost:3000")); // Add allowed origins
    configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS")); // Add allowed HTTP methods
    configuration.setAllowedHeaders(List.of("Authorization", "Content-Type")); // Add allowed headers
    configuration.setAllowCredentials(true); // Allow credentials (cookies, authorization headers, etc.)

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration); // Apply CORS configuration to all endpoints
    return source;
  }

}
