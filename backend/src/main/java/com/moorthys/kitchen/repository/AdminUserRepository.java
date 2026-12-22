package com.moorthys.kitchen.repository;
import java.util.List;
import com.moorthys.kitchen.entity.AdminUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AdminUserRepository extends JpaRepository<AdminUser, Long> {


    Optional<AdminUser> findByEmail(String email);

    Optional<AdminUser> findByPhone(String phone);

    boolean existsByEmail(String email);

    List<AdminUser> findByRole(String role);

}