package com.ai.service;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ai.repository.CategoryRepository;

import jakarta.servlet.http.HttpServletRequest;

@Service
public class CategoryService {

  @Autowired
  private CategoryRepository categoryRepository;

  public Map<String, Object> addCategory(Map<String, Object> payload, HttpServletRequest request) {
    return categoryRepository.addCategory(payload, request);
  }

  public Map<String, Object> EditCategory(Map<String, Object> payload, HttpServletRequest request) {
    return categoryRepository.EditCategory(payload, request);
  }

}
