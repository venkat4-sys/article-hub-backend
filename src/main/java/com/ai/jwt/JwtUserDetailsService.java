package com.ai.jwt;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Map;

@Component
public class JwtUserDetailsService implements UserDetailsService {

  @Autowired
  private NamedParameterJdbcTemplate jdbcTemplate;

  String sql = "SELECT user_id, name, password FROM user_tbl WHERE email = :email";

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    MapSqlParameterSource params = new MapSqlParameterSource();
    params.addValue("email", username);

    try {
      Map<String, Object> user = jdbcTemplate.queryForMap(sql, params);
      String password = (String) user.get("password");

      return new User(
          username, // username
          password, // password
          new ArrayList<>()); // authorities/roles
    } catch (Exception e) {
      throw new UsernameNotFoundException("User not found with email: " + username);
    }
  }

}
