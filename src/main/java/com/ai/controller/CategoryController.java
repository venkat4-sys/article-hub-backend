package com.ai.controller;

import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ai.service.CategoryService;
import com.ai.constants.MappingConstants;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping(MappingConstants.CATEGORY_MODULE)
public class CategoryController {

  @Autowired
  private CategoryService categoryService;

  @PostMapping(value = MappingConstants.ADD_CATEGORY)
  public ResponseEntity<?> addCategory(@RequestBody Map<String, Object> payload, HttpServletRequest request) {

    return Optional.ofNullable(categoryService.addCategory(payload, request))
        .map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.status(500).body(Map.of("error", "Failed to add category")));

  }

  @PostMapping(value = MappingConstants.EDIT_CATEGORY)
  public ResponseEntity<?> EditCategory(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
    return Optional.ofNullable(categoryService.EditCategory(payload, request))
        .map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.status(500).body(Map.of("error", "Failed to edit category")));
  }

}
