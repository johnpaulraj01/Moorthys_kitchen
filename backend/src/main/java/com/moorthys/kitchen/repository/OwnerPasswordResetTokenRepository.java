
package com.moorthys.kitchen.repository;

import com.moorthys.kitchen.entity.OwnerPasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OwnerPasswordResetTokenRepository
        extends JpaRepository<OwnerPasswordResetToken, Long> {

    Optional<OwnerPasswordResetToken> findByTokenHash(String tokenHash);

    void deleteByEmail(String email);
}
