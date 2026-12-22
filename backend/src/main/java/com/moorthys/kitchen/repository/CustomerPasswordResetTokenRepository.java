package com.moorthys.kitchen.repository;

import com.moorthys.kitchen.entity.CustomerPasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CustomerPasswordResetTokenRepository
        extends JpaRepository<CustomerPasswordResetToken, Long> {
    Optional<CustomerPasswordResetToken> findByTokenHash(String tokenHash);
    void deleteByEmail(String email);
}
