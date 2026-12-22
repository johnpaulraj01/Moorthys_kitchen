package com.moorthys.kitchen.controller;

import com.moorthys.kitchen.dto.CustomerAuthRequest;
import com.moorthys.kitchen.dto.CustomerAuthResponse;
import com.moorthys.kitchen.service.CustomerAuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/customer/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class CustomerAuthController {
    private final CustomerAuthService customerAuthService;

    public CustomerAuthController(CustomerAuthService customerAuthService) {
        this.customerAuthService = customerAuthService;
    }

    @PostMapping("/register")
    public CustomerAuthResponse register(@Valid @RequestBody CustomerAuthRequest request) {
        return customerAuthService.register(request);
    }

    @PostMapping("/login")
    public CustomerAuthResponse login(@Valid @RequestBody CustomerAuthRequest request) {
        return customerAuthService.login(request);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(@RequestBody Map<String, String> body) {
        customerAuthService.forgotPassword(body.getOrDefault("email", ""));
        return ResponseEntity.ok("If the account exists, a password reset link will be sent.");
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestBody Map<String, String> body) {
        customerAuthService.resetPassword(
                body.getOrDefault("token", ""),
                body.getOrDefault("newPassword", "")
        );
        return ResponseEntity.ok("Customer password reset successfully.");
    }
}
