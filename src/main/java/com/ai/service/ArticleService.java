package com.ai.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ai.repository.ArticleRepository;

import jakarta.servlet.http.HttpServletRequest;

@Service
public class ArticleService {

  @Autowired
  private ArticleRepository articleRepository;

  public Map<String, Object> dropdowns(HttpServletRequest request) {
    return articleRepository.dropdowns(request);
  }

  public Map<String, Object> addArticle(Map<String, Object> payload, HttpServletRequest request) {
    return articleRepository.addArticle(payload, request);
  }

  public List<Map<String, Object>> getAllArticles(HttpServletRequest request) {
    return articleRepository.getAllArticles(request);
  }

  public List<Map<String, Object>> getPublishedArticles(HttpServletRequest request) {
    return articleRepository.getPublishedArticles(request);
  }

  public Map<String, Object> getArticleById(Integer articleId, HttpServletRequest request) {
    return articleRepository.getArticleById(articleId, request);
  }

  public Map<String, Object> editArticle(Map<String, Object> payload, HttpServletRequest request) {
    return articleRepository.EditArticle(payload, request);
  }

  public Map<String, Object> deleteArticle(Integer articleId, HttpServletRequest request) {
    return articleRepository.deleteArticle(articleId, request);
  }

}
