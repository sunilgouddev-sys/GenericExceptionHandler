package com.vam.genai.login.auth.controller;

import com.vam.genai.login.auth.exception.BusinessException;
import com.vam.genai.login.auth.exception.ValidationException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/demo")
public class DemoController {

    @GetMapping("/validation-error")
    public ResponseEntity<?> triggerValidationError() {
        throw new ValidationException("Invalid input data provided");
    }

    @GetMapping("/business-error")
    public ResponseEntity<?> triggerBusinessError() {
        throw new BusinessException("Business rule violation: Operation not allowed");
    }

    @GetMapping("/system-error")
    public ResponseEntity<?> triggerSystemError() {
        throw new RuntimeException("Database connection failed");
    }

    @PostMapping("/validate")
    public ResponseEntity<?> validateData(@Valid @RequestBody DemoRequest request) {
        return ResponseEntity.ok("Data is valid: " + request.getName());
    }

    @GetMapping("/type-error/{id}")
    public ResponseEntity<?> typeError(@PathVariable Long id) {
        return ResponseEntity.ok("ID: " + id);
    }

    @Data
    static class DemoRequest {
        @NotBlank(message = "Name is required")
        private String name;
    }
}