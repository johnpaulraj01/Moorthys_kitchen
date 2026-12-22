package com.moorthys.kitchen.service;

import com.moorthys.kitchen.dto.CustomerAuthRequest;
import com.moorthys.kitchen.dto.CustomerAuthResponse;
import com.moorthys.kitchen.entity.Customer;
import com.moorthys.kitchen.entity.CustomerPasswordResetToken;
import com.moorthys.kitchen.repository.CustomerPasswordResetTokenRepository;
import com.moorthys.kitchen.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

@Service
public class CustomerAuthService {
    private final CustomerRepository customerRepository;
    private final CustomerPasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.customer-reset-url:http://localhost:4200/customer/reset-password}")
    private String resetUrl;

    public CustomerAuthService(CustomerRepository customerRepository,
                               CustomerPasswordResetTokenRepository tokenRepository,
                               PasswordEncoder passwordEncoder,
                               EmailService emailService) {
        this.customerRepository = customerRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    @Transactional
    public CustomerAuthResponse register(CustomerAuthRequest request) {
        String email = request.email().trim().toLowerCase();
        if (request.name() == null || request.name().trim().length() < 3) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name is required");
        }
        if (customerRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account already exists");
        }

        Customer customer = new Customer();
        customer.setName(request.name().trim());
        customer.setEmail(email);
        customer.setPhone(request.phone());
        customer.setPassword(passwordEncoder.encode(request.password()));
        customer = customerRepository.save(customer);
        return new CustomerAuthResponse(customer.getId(), customer.getName(),
                customer.getEmail(), customer.getPhone());
    }

    @Transactional(readOnly = true)
    public CustomerAuthResponse login(CustomerAuthRequest request) {
        String identifier = request.email() == null ? "" : request.email().trim();
        Optional<Customer> customerMatch = identifier.matches("[0-9]{10}")
                ? customerRepository.findByPhone(identifier)
                : customerRepository.findByEmail(identifier.toLowerCase());
        Customer customer = customerMatch.orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Invalid email, mobile number or password"));
        if (!Boolean.TRUE.equals(customer.getActive())
                || !passwordEncoder.matches(request.password(), customer.getPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        return new CustomerAuthResponse(customer.getId(), customer.getName(),
                customer.getEmail(), customer.getPhone());
    }

    @Transactional
    public void forgotPassword(String email) {
        Customer customer = customerRepository.findByEmail(email.trim().toLowerCase())
                .filter(item -> Boolean.TRUE.equals(item.getActive()))
                .orElse(null);
        if (customer == null) return;

        tokenRepository.deleteByEmail(customer.getEmail());
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        CustomerPasswordResetToken reset = new CustomerPasswordResetToken();
        reset.setEmail(customer.getEmail());
        reset.setTokenHash(hashToken(token));
        reset.setExpiresAt(LocalDateTime.now().plusMinutes(15));
        reset.setUsed(false);
        tokenRepository.save(reset);

        emailService.sendCustomerPasswordResetEmail(
                customer.getEmail(), resetUrl + "?token=" + token);
    }

    @Transactional
    public void resetPassword(String token, String password) {
        CustomerPasswordResetToken reset = tokenRepository.findByTokenHash(hashToken(token))
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired reset link"));
        if (reset.isUsed() || reset.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Invalid or expired reset link");
        }
        Customer customer = customerRepository.findByEmail(reset.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Customer account not found"));
        customer.setPassword(passwordEncoder.encode(password));
        customerRepository.save(customer);
        reset.setUsed(true);
        tokenRepository.save(reset);
    }

    private String hashToken(String token) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256")
                            .digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            throw new IllegalStateException("Could not process reset token");
        }
    }
}
