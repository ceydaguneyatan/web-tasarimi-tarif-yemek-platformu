package com.tarifplatformu.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record AuthLoginRequest (
        @NotBlank(message = "Kullanıcı adı veya e-posta zorunludur") String username,
        @NotBlank(message = "Şifre zorunludur") String password
) {}
