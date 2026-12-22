
package com.moorthys.kitchen.controller;

import com.moorthys.kitchen.dto.OwnerForgotPasswordRequest;
import com.moorthys.kitchen.dto.OwnerPasswordResetRequest;
import com.moorthys.kitchen.service.OwnerPasswordRecoveryService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class OwnerPasswordRecoveryController {

    private final OwnerPasswordRecoveryService recoveryService;

    public OwnerPasswordRecoveryController(
            OwnerPasswordRecoveryService recoveryService) {
        this.recoveryService = recoveryService;
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(
            @Valid @RequestBody OwnerForgotPasswordRequest request) {

        recoveryService.requestPasswordReset(request.getEmail());

        return ResponseEntity.ok(
                "If the account exists, a password reset link will be sent."
        );
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(
            @Valid @RequestBody OwnerPasswordResetRequest request) {

        recoveryService.resetPassword(
                request.getToken(),
                request.getNewPassword()
        );

        return ResponseEntity.ok(
                "Owner password reset successfully."
        );
    }
}
