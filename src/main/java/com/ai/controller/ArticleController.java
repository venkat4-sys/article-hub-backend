package com.ai.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ai.service.ArticleService;
import com.ai.constants.MappingConstants;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping(MappingConstants.ARTICLE_MODULE)
public class ArticleController {

  @Autowired
  private ArticleService articleService;

  @GetMapping(value = MappingConstants.ARTICLE_DROPDOWNS)
  public ResponseEntity<?> dropdowns(HttpServletRequest request) {
    return Optional.ofNullable(articleService.dropdowns(request))
        .map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.status(500).body(Map.of("error", "Failed to retrieve dropdown data")));
  }

  @PostMapping(value = MappingConstants.ADD_ARTICLE)
  public ResponseEntity<?> addArticle(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
    return Optional.ofNullable(articleService.addArticle(payload, request))
        .map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.status(500).body(Map.of("error", "Failed to add article")));
  }

  @GetMapping(value = MappingConstants.GET_ALL_ARTICLES)
  public ResponseEntity<?> getAllArticles(HttpServletRequest request) {
    return Optional.ofNullable(articleService.getAllArticles(request))
        .map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.status(500).body(List.of()));
  }

  @GetMapping(value = MappingConstants.GET_PUBLISHED_ARTICLES)
  public ResponseEntity<?> getPublishedArticles(HttpServletRequest request) {
    return Optional.ofNullable(articleService.getPublishedArticles(request))
        .map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.status(500).body(List.of()));
  }

  @GetMapping(value = MappingConstants.GET_ARTICLE_BY_ID)
  public ResponseEntity<?> getArticleById(@RequestParam Integer articleId, HttpServletRequest request) {
    return Optional.ofNullable(articleService.getArticleById(articleId, request))
        .map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.status(404).body(Map.of("error", "Article not found")));
  }

  @PostMapping(value = MappingConstants.EDIT_ARTICLE)
  public ResponseEntity<?> editArticle(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
    return Optional.ofNullable(articleService.editArticle(payload, request))
        .map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.status(500).body(Map.of("error", "Failed to edit article")));
  }

  @DeleteMapping(value = MappingConstants.DELETE_ARTICLE)
  public ResponseEntity<?> deleteArticle(@RequestParam Integer articleId, HttpServletRequest request) {
    return Optional.ofNullable(articleService.deleteArticle(articleId, request))
        .map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.status(500).body(Map.of("error", "Failed to delete article")));
  }

}
