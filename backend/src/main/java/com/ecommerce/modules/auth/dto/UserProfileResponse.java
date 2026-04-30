package com.ecommerce.modules.auth.dto;

import com.ecommerce.modules.auth.entity.UserRole;
import java.util.UUID;

public record UserProfileResponse(
        UUID id,
        String name,
        String email,
        String phone,
        UserRole role
) {}
