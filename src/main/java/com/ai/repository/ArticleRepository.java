package com.ai.repository;

import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.ai.jwt.JwtUtil;

import jakarta.servlet.http.HttpServletRequest;

@Repository
public class ArticleRepository {

  @Autowired
  private JwtUtil jwtUtil;

  @Autowired
  private Properties articleQueryBean;

  @Autowired
  private JdbcTemplate jdbcTemplate;

  @Autowired
  private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

  public Map<String, Object> dropdowns(HttpServletRequest request) {
    Map<String, Object> response = new java.util.HashMap<>();

    String categorySql = """
              SELECT category_id, name FROM category_tbl
        """;
    String statusSql = """
              SELECT STATUS_ID,STATUS_NAME FROM status_tbl
        """;

    try {

      response.put("categories", jdbcTemplate.queryForList(categorySql));
      response.put("statuses", jdbcTemplate.queryForList(statusSql));

    } catch (Exception e) {
      e.printStackTrace();
    }

    return response;
  }

  public Map<String, Object> addArticle(Map<String, Object> payload, HttpServletRequest request) {
    Map<String, Object> response = new java.util.HashMap<>();

    String sql = articleQueryBean.getProperty("ARTICLE_CREATION");

    Integer userId = jwtUtil.extractUserId(request);

    MapSqlParameterSource params = new MapSqlParameterSource();
    params.addValue("title", payload.get("title"));
    params.addValue("description", payload.get("description"));
    params.addValue("category_id", payload.get("category_id"));
    params.addValue("status_id", payload.get("status_id"));
    params.addValue("CREATED_BY", userId);

    try {
      int i = namedParameterJdbcTemplate.update(sql, params);
      if (i > 0) {
        response.put("message", "Article added successfully");
      }
    } catch (Exception e) {
      response.put("error", "Error adding article: " + e.getMessage());
      e.printStackTrace();
    }

    return response;
  }

  public List<Map<String, Object>> getAllArticles(HttpServletRequest request) {
    String sql = articleQueryBean.getProperty("GET_ALL_ARTICLES");
    try {
      return jdbcTemplate.queryForList(sql);
    } catch (Exception e) {
      e.printStackTrace();
      return new java.util.ArrayList<>();
    }
  }

  public List<Map<String, Object>> getPublishedArticles(HttpServletRequest request) {
    String sql = articleQueryBean.getProperty("GET_PUBLISHED_ARTICLES");
    try {
      return jdbcTemplate.queryForList(sql);
    } catch (Exception e) {
      e.printStackTrace();
      return new java.util.ArrayList<>();
    }
  }

  public Map<String, Object> getArticleById(Integer articleId, HttpServletRequest request) {
    String sql = articleQueryBean.getProperty("GET_ARTICLE_BY_ID");
    MapSqlParameterSource params = new MapSqlParameterSource();
    params.addValue("article_id", articleId);
    Integer userId = jwtUtil.extractUserId(request);
    params.addValue("created_by", userId);
    try {
      return namedParameterJdbcTemplate.queryForMap(sql, params);
    } catch (Exception e) {
      e.printStackTrace();
      return new java.util.HashMap<>();
    }

  }

  public Map<String, Object> EditArticle(Map<String, Object> payload, HttpServletRequest request) {
    Map<String, Object> response = new java.util.HashMap<>();

    String sql = articleQueryBean.getProperty("ARTICLE_EDIT");

    Integer userId = jwtUtil.extractUserId(request);

    MapSqlParameterSource params = new MapSqlParameterSource();
    params.addValue("title", payload.get("title"));
    params.addValue("description", payload.get("description"));
    params.addValue("category_id", payload.get("category_id"));
    params.addValue("status_id", payload.get("status_id"));
    params.addValue("updated_by", userId);
    params.addValue("article_id", payload.get("article_id"));

    try {
      int i = namedParameterJdbcTemplate.update(sql, params);
      if (i > 0) {
        response.put("message", "Article updated successfully");
      }
    } catch (Exception e) {
      response.put("error", "Error updating article: " + e.getMessage());
      e.printStackTrace();
    }

    return response;

  }

  public Map<String, Object> deleteArticle(Integer articleId, HttpServletRequest request) {
    Map<String, Object> response = new java.util.HashMap<>();

    String sql = articleQueryBean.getProperty("ARTICLE_DELETE");

    MapSqlParameterSource params = new MapSqlParameterSource();
    params.addValue("article_id", articleId);

    try {
      int i = namedParameterJdbcTemplate.update(sql, params);
      if (i > 0) {
        response.put("message", "Article deleted successfully");
      }
    } catch (Exception e) {
      response.put("error", "Error deleting article: " + e.getMessage());
      e.printStackTrace();
    }

    return response;
  }
}
