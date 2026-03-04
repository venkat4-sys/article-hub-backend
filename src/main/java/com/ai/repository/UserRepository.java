package com.ai.repository;

import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;

import com.ai.jwt.JwtUtil;

import jakarta.servlet.http.HttpServletRequest;

@Repository
public class UserRepository {

  @Autowired
  private JdbcTemplate jdbcTemplate;

  @Autowired
  JwtUtil jwtUtil;

  @Autowired
  private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

  @Autowired
  private PasswordEncoder passwordEncoder;

  /**
   * Get user ID by email/username from the database.
   *
   * @param email The email/username of the user.
   * @return The user ID, or null if the user is not found.
   */
  public Integer getUserIdByEmail(String email) {
    try {
      String sql = "SELECT user_id FROM user_tbl WHERE email = ?";
      return jdbcTemplate.queryForObject(sql, Integer.class, email);
    } catch (Exception e) {
      return null; // Return null if the user is not found
    }
  }

  /**
   * Get all users except the logged-in user and admin users.
   *
   * @param loggedInUserId The ID of the currently logged-in user.
   * @return A list of users (name, email) formatted as a string.
   */
  public java.util.List<Map<String, Object>> getAllUsersExceptAdminAndLoggedIn(HttpServletRequest request) {
    try {
      String sql = """
          SELECT user_id, name, email,is_active
                   FROM user_tbl
                   WHERE  user_id != :user_id AND role_id != 1
          """;
      Integer user_id = jwtUtil.extractUserId(request);
      MapSqlParameterSource params = new MapSqlParameterSource();
      params.addValue("user_id", user_id);
      return namedParameterJdbcTemplate.queryForList(sql, params);
    } catch (Exception e) {
      return new java.util.ArrayList<>();
    }
  }

  public Map<String, Object> addUser(Map<String, Object> payload, HttpServletRequest request) {

    Integer id = jwtUtil.extractUserId(request);

    Map<String, Object> response = new HashMap<>();

    String sql = """
        INSERT INTO USER_TBL (name,Email, password,is_active,created_by,role_id) VALUES (:name, :email,:password,false,:created_by,2)
        """;

    MapSqlParameterSource parameters = new MapSqlParameterSource();
    parameters.addValue("name", payload.get("name"));
    parameters.addValue("email", payload.get("email"));
    parameters.addValue("password", passwordEncoder.encode(payload.get("password").toString()));
    parameters.addValue("created_by", id);

    try {
      int i = namedParameterJdbcTemplate.update(sql, parameters);
      if (i > 0) {
        response.put("message", "User added successfully");
        return response;
      }

    } catch (Exception e) {
      response.put("error", "Error adding user: " + e.getMessage());
      return response;
    }
    return response;
  }

  public Map<String, Object> EditUser(Map<String, Object> payload, HttpServletRequest request) {
    Integer id = jwtUtil.extractUserId(request);

    Map<String, Object> response = new HashMap<>();

    String sql = """
        UPDATE USER_TBL SET name=:name, email=:email, modified_by=:modified_by WHERE user_id=:user_id
        """;

    MapSqlParameterSource parameters = new MapSqlParameterSource();
    parameters.addValue("name", payload.get("name"));
    parameters.addValue("email", payload.get("email"));
    parameters.addValue("modified_by", id);
    parameters.addValue("user_id", payload.get("user_id"));

    try {
      int i = namedParameterJdbcTemplate.update(sql, parameters);
      if (i > 0) {
        response.put("message", "User updated successfully");
        return response;
      }

    } catch (Exception e) {
      response.put("error", "Error updating user: " + e.getMessage());
      return response;
    }
    return response;

  }

  public Map<String, Object> activeSwitch(Map<String, Object> payload, HttpServletRequest request) {
    Integer id = jwtUtil.extractUserId(request);

    Map<String, Object> response = new HashMap<>();

    String sql = """
        UPDATE USER_TBL SET is_active=:is_active, modified_by=:modified_by WHERE user_id=:user_id
        """;

    MapSqlParameterSource parameters = new MapSqlParameterSource();
    parameters.addValue("is_active", payload.get("is_active"));
    parameters.addValue("modified_by", id);
    parameters.addValue("user_id", payload.get("user_id"));

    try {
      int i = namedParameterJdbcTemplate.update(sql, parameters);
      if (i > 0) {
        response.put("message", "User status updated successfully");
        return response;
      }

    } catch (Exception e) {
      response.put("error", "Error updating user status: " + e.getMessage());
      return response;
    }
    return response;

  }

  public boolean getUserStatus(String email) {

    String sql = """
        SELECT is_active FROM user_tbl WHERE email = :email
         """;
    try {

      MapSqlParameterSource params = new MapSqlParameterSource();
      params.addValue("email", email);

      Boolean isActive = namedParameterJdbcTemplate.queryForObject(sql, params, Boolean.class);

      return isActive;
    } catch (Exception e) {
      Map<String, Object> response = new HashMap<>();
      response.put("error", "Error retrieving user status: " + e.getMessage());
      return false;
    }

  }

}
