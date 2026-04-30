package com.ecommerce.modules.product.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record ProductCreateRequest(
        @NotBlank(message = "اسم المنتج بالعربية مطلوب")
        String nameAr,
        @NotBlank(message = "اسم المنتج بالإنجليزية مطلوب")
        String nameEn,
        @NotBlank(message = "وصف المنتج بالعربية مطلوب")
        String descriptionAr,
        @NotBlank(message = "وصف المنتج بالإنجليزية مطلوب")
        String descriptionEn,
        @NotNull(message = "السعر مطلوب")
        @DecimalMin(value = "0.0", inclusive = false, message = "السعر يجب أن يكون أكبر من صفر")
        BigDecimal price,
        @DecimalMin(value = "0.0", inclusive = false, message = "سعر البيع يجب أن يكون أكبر من صفر")
        BigDecimal salePrice,
        @NotNull(message = "المخزون مطلوب")
        @Min(value = 0, message = "المخزون لا يمكن أن يكون بالسالب")
        Integer stockQuantity,
        @NotBlank(message = "SKU مطلوب")
        String sku,
        @NotNull(message = "الفئة مطلوبة")
        UUID categoryId,
        Boolean active,
        Boolean featured,
        String metaTitle,
        String metaDescription,
        List<String> images
) {}
