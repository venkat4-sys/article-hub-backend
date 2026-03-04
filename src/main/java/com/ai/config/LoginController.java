package com.ai.config;

import com.ai.jwt.JwtRequest;
import com.ai.jwt.JwtUtil;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class LoginController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private com.ai.repository.UserRepository userRepository;

    @PostMapping("/authenticate")
    public ResponseEntity<?> login(@RequestBody JwtRequest loginRequest) {
        try {
            // Authenticate the user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));

            // Generate JWT token
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            // Extract userId and active status from database
            Integer userId = userRepository.getUserIdByEmail(userDetails.getUsername());
            boolean isActive = userRepository.getUserStatus(userDetails.getUsername());

            if (!isActive) {
                return ResponseEntity.status(403).body(Map.of("error", "please Wait for admin approval"));
            }

            String token = jwtUtil.generateToken(userDetails.getUsername(), userId);

            // Return the token with HTTP 200 status
            return ResponseEntity.ok(Map.of("token", token));
        } catch (Exception e) {
            // Return HTTP 401 Unauthorized if authentication fails
            return ResponseEntity.status(401).body(Map.of("error", "Invalid username or password"));
        }
    }
}
