package com.vam.genai.login.auth.service.impl;

import com.vam.genai.login.auth.exception.BusinessException;
import com.vam.genai.login.auth.exception.ValidationException;
import com.vam.genai.login.auth.model.User;
import com.vam.genai.login.auth.model.Role;
import com.vam.genai.login.auth.repository.UserRepository;
import com.vam.genai.login.auth.service.LoginService;
import com.vam.genai.login.auth.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class LoginServiceImpl implements LoginService, UserDetailsService {
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    @Override
    public String login(String username, String password, AuthenticationManager authenticationManager) {
        validateLoginInput(username, password);
        
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password)
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new BusinessException("User account not found for: " + username));
            
            return jwtUtil.generateToken(user);
        } catch (BadCredentialsException e) {
            throw new BusinessException("Invalid credentials provided", e);
        } catch (Exception e) {
            throw new BusinessException("Login failed due to system error", e);
        }
    }
    
    private void validateLoginInput(String username, String password) {
        if (!StringUtils.hasText(username)) {
            throw new ValidationException("Username is required");
        }
        if (!StringUtils.hasText(password)) {
            throw new ValidationException("Password is required");
        }
        if (username.length() < 3) {
            throw new ValidationException("Username must be at least 3 characters long");
        }
        if (password.length() < 6) {
            throw new ValidationException("Password must be at least 6 characters long");
        }
    }

    @Override
    public void logout(String token) {
        // Stateless JWT: logout is handled on client side by deleting token
    }

    @Override
    public boolean validateToken(String token) {
        if (!StringUtils.hasText(token)) {
            throw new ValidationException("Token is required");
        }
        try {
            return jwtUtil.validateToken(token);
        } catch (Exception e) {
            throw new BusinessException("Token validation failed", e);
        }
    }

    @Override
    public User getUserFromToken(String token) {
        if (!StringUtils.hasText(token)) {
            throw new ValidationException("Token is required");
        }
        
        try {
            String username = jwtUtil.extractUsername(token);
            return userRepository.findByUsername(username)
                    .orElseThrow(() -> new BusinessException("User not found for token"));
        } catch (Exception e) {
            if (e instanceof BusinessException || e instanceof ValidationException) {
                throw e;
            }
            throw new BusinessException("Failed to extract user from token", e);
        }
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        if (!StringUtils.hasText(username)) {
            throw new ValidationException("Username is required");
        }
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(user.getRoles().stream().map(Role::getName).toArray(String[]::new))
                .build();
    }
}
