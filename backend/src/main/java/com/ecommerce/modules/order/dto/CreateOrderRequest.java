package com.ecommerce.modules.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import java.util.List;
import java.util.UUID;

public record CreateOrderRequest(
        @NotEmpty(message = "عناصر الطلب مطلوبة")
        @Valid
        List<OrderItemInput> items,
        @NotBlank(message = "الاسم الكامل مطلوب")
        String fullName,
        @NotBlank(message = "رقم الهاتف مطلوب")
        @Pattern(regexp = "^(010|011|012|015)[0-9]{8}$", message = "رقم الهاتف المصري غير صحيح")
        String phone,
        @NotBlank(message = "المحافظة مطلوبة")
        String governorate,
        @NotBlank(message = "المدينة مطلوبة")
        String city,
        @NotBlank(message = "الشارع مطلوب")
        String street,
        String paymentMethod,
        String notes
) {
    public record OrderItemInput(
            @NotNull(message = "معرف المنتج مطلوب")
            UUID productId,
            @NotNull(message = "الكمية مطلوبة")
            @Positive(message = "الكمية يجب أن تكون أكبر من صفر")
            Integer quantity
    ) {}
}
