
package com.moorthys.kitchen.controller;

import com.moorthys.kitchen.dto.StaffCreateRequest;
import com.moorthys.kitchen.dto.StaffPasswordResetRequest;
import com.moorthys.kitchen.service.StaffService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/staff")
@CrossOrigin(origins = "http://localhost:4200")
public class StaffController {

    private final StaffService staffService;

    public StaffController(StaffService staffService) {
        this.staffService = staffService;
    }

    @GetMapping
    public ResponseEntity<?> getAllStaff() {
        return ResponseEntity.ok(staffService.getAllStaff());
    }

    @PostMapping
    public ResponseEntity<String> createStaff(
            @RequestBody StaffCreateRequest request) {

        staffService.createStaff(request);

        return ResponseEntity.ok(
                "Staff account created successfully"
        );
    }

    @PutMapping("/{id}/password")
    public ResponseEntity<String> resetStaffPassword(
            @PathVariable Long id,
            @RequestBody StaffPasswordResetRequest request) {

        staffService.resetStaffPassword(
                id,
                request.getPassword()
        );

        return ResponseEntity.ok(
                "Staff password reset successfully"
        );
    }
}
