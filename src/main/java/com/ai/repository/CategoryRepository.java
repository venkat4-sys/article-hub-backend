package com.ai.repository;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.ai.jwt.JwtUtil;

import jakarta.servlet.http.HttpServletRequest;

@Repository
public class CategoryRepository {

  @Autowired
  JwtUtil jwtUtil;

  @Autowired
  private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

  public Map<String, Object> addCategory(Map<String, Object> payload, HttpServletRequest request) {

    Integer id = jwtUtil.extractUserId(request);

    Map<String, Object> response = new java.util.HashMap<>();

    String sql = """
        INSERT INTO category_tbl (name, created_by, created_at) VALUES (:name, :created_by, NOW())
         """;

    MapSqlParameterSource params = new MapSqlParameterSource();
    params.addValue("name", payload.get("name"));
    params.addValue("created_by", id);

    int i = namedParameterJdbcTemplate.update(sql, params);
    if (i > 0) {
      response.put("message", "Category added successfully");
    }
    return response;
  }

  public Map<String, Object> EditCategory(Map<String, Object> payload, HttpServletRequest request) {

    Map<String, Object> response = new HashMap<>();

    String sql = """
        UPDATE category_tbl SET name=:name, updated_by=:updated_by,updated_at=NOW() WHERE category_id=:category_id
        """;

    MapSqlParameterSource parameters = new MapSqlParameterSource();
    parameters.addValue("name", payload.get("name"));
    parameters.addValue("updated_by", jwtUtil.extractUserId(request));
    parameters.addValue("category_id", payload.get("category_id"));

    try {
      int i = namedParameterJdbcTemplate.update(sql, parameters);
      if (i > 0) {
        response.put("message", "Category updated successfully");
        return response;
      }

    } catch (Exception e) {
      response.put("error", "Error updating category: " + e.getMessage());
      return response;
    }
    return response;

  }

}
