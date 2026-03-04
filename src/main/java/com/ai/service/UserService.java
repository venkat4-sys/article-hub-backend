package com.ai.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;

import com.ai.repository.UserRepository;

import jakarta.servlet.http.HttpServletRequest;

@Service
public class UserService {

  @Autowired
  private UserRepository userRepository;

  public Map<String, Object> addUser(Map<String, Object> payload, HttpServletRequest request) {
    return userRepository.addUser(payload, request);
  }

  public List<Map<String, Object>> getAllUsers(HttpServletRequest request) {
    return userRepository.getAllUsersExceptAdminAndLoggedIn(request);

  }

  public Map<String, Object> EditUser(Map<String, Object> payload, HttpServletRequest request) {
    return userRepository.EditUser(payload, request);
  }

  public Map<String, Object> activeSwitch(Map<String, Object> payload, HttpServletRequest request) {
    return userRepository.activeSwitch(payload, request);
  }
}
