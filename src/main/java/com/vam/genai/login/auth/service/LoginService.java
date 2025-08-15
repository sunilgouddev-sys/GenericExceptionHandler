package com.vam.genai.login.auth.service;

import com.vam.genai.login.auth.model.User;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface LoginService extends UserDetailsService {
    String login(String username, String password, org.springframework.security.authentication.AuthenticationManager authenticationManager);
    void logout(String token);
    boolean validateToken(String token);
    User getUserFromToken(String token);
}
