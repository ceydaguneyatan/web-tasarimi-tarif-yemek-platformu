package com.tarifplatformu.backend.dto;

public record UserSummaryDto(
        Long id,
        String username,
        String email,
        String role
) {}
