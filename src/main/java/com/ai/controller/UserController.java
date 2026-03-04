package com.ai.controller;

import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;

import com.ai.service.UserService;
import com.ai.constants.MappingConstants;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping(MappingConstants.USER_MODULE)
public class UserController {

  @Autowired
  private UserService userService;

  @PostMapping(value = MappingConstants.ADD_USER)
  public ResponseEntity<?> addUser(@RequestBody Map<String, Object> payload, HttpServletRequest request) {

    return Optional.ofNullable(userService.addUser(payload, request))
        .map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.status(500).body(Map.of("error", "Failed to add user")));

  }

  @GetMapping(value = MappingConstants.GET_ALL_USERS)
  public ResponseEntity<?> getAllUsers(HttpServletRequest request) {

    return Optional.ofNullable(userService.getAllUsers(request))
        .map(ResponseEntity::ok)
        .orElseGet(
            () -> ResponseEntity.status(500).body(java.util.List.of(Map.of("error", "Failed to retrieve users"))));

  }

  @PostMapping(value = MappingConstants.EDIT_USER)
  public ResponseEntity<?> EditUser(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
    return Optional.ofNullable(userService.EditUser(payload, request))
        .map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.status(500).body(Map.of("error", "Failed to edit user")));
  }

  @PostMapping(value = MappingConstants.ACTIVE_SWITCH)
  public ResponseEntity<?> activeSwitch(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
    return Optional.ofNullable(userService.activeSwitch(payload, request))
        .map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.status(500).body(Map.of("error", "Failed to update user status")));
  }

}
