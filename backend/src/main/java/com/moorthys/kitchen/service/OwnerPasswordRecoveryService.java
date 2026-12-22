
package com.moorthys.kitchen.service;

import com.moorthys.kitchen.entity.AdminUser;
import com.moorthys.kitchen.entity.OwnerPasswordResetToken;
import com.moorthys.kitchen.repository.AdminUserRepository;
import com.moorthys.kitchen.repository.OwnerPasswordResetTokenRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class OwnerPasswordRecoveryService {

    private final AdminUserRepository adminRepository;
    private final OwnerPasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.frontend.reset-url}")
    private String resetUrl;

    public OwnerPasswordRecoveryService(
            AdminUserRepository adminRepository,
            OwnerPasswordResetTokenRepository tokenRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService) {

        this.adminRepository = adminRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    @Transactional
    public void requestPasswordReset(String email) {

        AdminUser owner = adminRepository.findByEmail(email)
                .filter(user -> "OWNER".equals(user.getRole()))
                .filter(user -> Boolean.TRUE.equals(user.getActive()))
                .orElse(null);

        if (owner == null) {
            return;
        }

        tokenRepository.deleteByEmail(owner.getEmail());

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String token = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        OwnerPasswordResetToken resetToken =
                new OwnerPasswordResetToken();

        resetToken.setEmail(owner.getEmail());
        resetToken.setTokenHash(hashToken(token));
        resetToken.setExpiresAt(
                LocalDateTime.now().plusMinutes(15)
        );
        resetToken.setUsed(false);

        tokenRepository.save(resetToken);

        String link = resetUrl + "?token=" + token;

        emailService.sendOwnerPasswordResetEmail(link);
    }

    @Transactional
    public void resetPassword(String token, String newPassword) {

        String tokenHash = hashToken(token);

        OwnerPasswordResetToken resetToken =
                tokenRepository.findByTokenHash(tokenHash)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Invalid or expired reset link"
                                ));

        if (resetToken.isUsed()
                || resetToken.getExpiresAt().isBefore(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "Invalid or expired reset link"
            );
        }

        AdminUser owner = adminRepository.findByEmail(
                resetToken.getEmail()
        ).orElseThrow(() ->
                new IllegalArgumentException("Owner account not found")
        );

        if (!"OWNER".equals(owner.getRole())
                || !Boolean.TRUE.equals(owner.getActive())) {

            throw new IllegalArgumentException(
                    "Owner account is not active"
            );
        }

        owner.setPassword(passwordEncoder.encode(newPassword));
        adminRepository.save(owner);

        resetToken.setUsed(true);
        tokenRepository.save(resetToken);
    }

    private String hashToken(String token) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Could not process reset token",
                    exception
            );
        }
    }
}
