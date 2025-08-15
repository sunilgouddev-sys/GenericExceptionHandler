package com.vam.genai.login.auth.controller;

import com.vam.genai.login.auth.model.User;
import com.vam.genai.login.auth.service.LoginService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.security.Principal;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class LoginController {
    private final LoginService loginService;
    private final org.springframework.security.authentication.AuthenticationManager authenticationManager;

    @GetMapping("/login")
    public ModelAndView loginPage() {
        return new ModelAndView("login");
    }

    @PostMapping("/login")
    public ModelAndView loginWeb(@RequestParam(required = false) String username,
                                 @RequestParam(required = false) String password,
                                 Model model, HttpSession session) {
        try {
            String token = loginService.login(username, password, authenticationManager);
            session.setAttribute("token", token);
            session.setAttribute("username", username);
            return new ModelAndView("redirect:/landing");
        } catch (Exception e) {
            model.addAttribute("errorMsg", "Invalid username or password");
            return new ModelAndView("login");
        }
    }

    @GetMapping("/landing")
    public ModelAndView landingPage(HttpSession session, Model model, Authentication authentication) {
        String username = (String) session.getAttribute("username");
        if (username == null && (authentication == null || !authentication.isAuthenticated())) {
            return new ModelAndView("redirect:/login");
        }
        if (username == null && authentication != null) {
            username = authentication.getName();
        }
        
        boolean isAdmin = authentication != null && 
            authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
        
        model.addAttribute("username", username);
        model.addAttribute("isAdmin", isAdmin);
        return new ModelAndView("landing");
    }

    @GetMapping("/logout")
    public ModelAndView logoutPage(HttpSession session) {
        session.invalidate();
        return new ModelAndView("logout");
    }

    @PostMapping("/login/api")
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginRequest) {
        String username = loginRequest.get("username");
        String password = loginRequest.get("password");
        String token = loginService.login(username, password, authenticationManager);
        return ResponseEntity.ok(Map.of("token", token));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        loginService.logout(token);
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }

    @GetMapping("/validate")
    public ResponseEntity<?> validateToken(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        boolean valid = loginService.validateToken(token);
        return ResponseEntity.ok(Map.of("valid", valid));
    }

    @GetMapping("/user")
    public ResponseEntity<?> getUser(Principal principal) {
        return ResponseEntity.ok(Map.of("username", principal.getName()));
    }
}
