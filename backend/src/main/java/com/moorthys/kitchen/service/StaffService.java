
package com.moorthys.kitchen.service;

import java.util.List;
import java.util.stream.Collectors;

import com.moorthys.kitchen.dto.StaffCreateRequest;
import com.moorthys.kitchen.dto.StaffResponse;
import com.moorthys.kitchen.entity.AdminUser;
import com.moorthys.kitchen.repository.AdminUserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class StaffService {

    private final AdminUserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public StaffService(
            AdminUserRepository repository,
            PasswordEncoder passwordEncoder) {

        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public void resetStaffPassword(Long id, String newPassword) {

        AdminUser staff = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Staff account not found"));

        if (!"STAFF".equals(staff.getRole())) {
            throw new IllegalArgumentException(
                    "Only staff passwords can be reset here"
            );
        }

        staff.setPassword(passwordEncoder.encode(newPassword));

        repository.save(staff);
    }

    public List<StaffResponse> getAllStaff() {

        return repository.findByRole("STAFF")
                .stream()
                .map(staff -> new StaffResponse(
                        staff.getId(),
                        staff.getName(),
                        staff.getEmail(),
                        staff.getRole(),
                        staff.getActive()
                ))
                .collect(Collectors.toList());
    }

    public void createStaff(StaffCreateRequest request) {

        if (repository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException(
                    "Email is already registered"
            );
        }

        AdminUser staff = new AdminUser();

        staff.setName(request.getName());
        staff.setEmail(request.getEmail());
        staff.setPassword(
                passwordEncoder.encode(request.getPassword())
        );
        staff.setRole("STAFF");
        staff.setActive(true);

        repository.save(staff);
    }
}
