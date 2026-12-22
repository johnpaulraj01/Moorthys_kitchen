package com.moorthys.kitchen.dto;

import jakarta.validation.constraints.*;

public record CustomerAuthRequest(
        @Size(max = 150) String name,
        @NotBlank @Email @Size(max = 255) String email,
        @Size(max = 20) String phone,
        @NotBlank @Size(min = 8, max = 72) String password
) {}
