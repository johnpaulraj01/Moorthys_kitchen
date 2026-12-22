
package com.moorthys.kitchen.service;

import com.moorthys.kitchen.entity.AdminUser;
import com.moorthys.kitchen.repository.AdminUserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final AdminUserRepository adminUserRepository;

    public CustomUserDetailsService(AdminUserRepository adminUserRepository) {
        this.adminUserRepository = adminUserRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        String identifier = email == null ? "" : email.trim();
        AdminUser adminUser = (identifier.matches("[0-9]{10}")
                ? adminUserRepository.findByPhone(identifier)
                : adminUserRepository.findByEmail(identifier))
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        return User.builder()
                .username(adminUser.getEmail())
                .password(adminUser.getPassword())
                .roles(adminUser.getRole())
                .disabled(!Boolean.TRUE.equals(adminUser.getActive()))
                .build();
    }
}
