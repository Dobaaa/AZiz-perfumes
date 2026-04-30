package com.ecommerce.modules.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "الاسم مطلوب")
        String name,
        @NotBlank(message = "البريد الإلكتروني مطلوب")
        @Email(message = "صيغة البريد الإلكتروني غير صحيحة")
        String email,
        @NotBlank(message = "كلمة المرور مطلوبة")
        @Size(min = 8, message = "كلمة المرور يجب ألا تقل عن 8 أحرف")
        @Pattern(regexp = ".*\\d.*", message = "كلمة المرور يجب أن تحتوي على رقم واحد على الأقل")
        String password,
        @NotBlank(message = "رقم الهاتف مطلوب")
        @Pattern(
                regexp = "^(010|011|012|015)[0-9]{8}$",
                message = "رقم الهاتف المصري غير صحيح"
        )
        String phone
) {}
