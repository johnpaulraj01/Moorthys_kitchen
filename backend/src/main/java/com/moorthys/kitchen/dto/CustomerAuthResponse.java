package com.moorthys.kitchen.dto;

public record CustomerAuthResponse(
        Long id,
        String name,
        String email,
        String phone
) {}
