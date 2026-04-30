package com.ecommerce.modules.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequest(
        @NotBlank(message = "Refresh token مطلوب")
        String refreshToken
) {}
