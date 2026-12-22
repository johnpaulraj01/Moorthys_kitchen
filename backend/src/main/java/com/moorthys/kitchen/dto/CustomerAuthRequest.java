package com.moorthys.kitchen.dto;

import jakarta.validation.constraints.*;

public record CustomerAuthRequest(
        @Size(min = 3, max = 150) String name,
        @NotBlank @Email @Size(max = 255) String email,
        @Pattern(regexp = "[0-9]{10}") String phone,
        @NotBlank @Size(min = 8, max = 72) String password
) {}
