package com.ecommerce.modules.product.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record ProductDTO(
        UUID id,
        String nameAr,
        String nameEn,
        String slug,
        String descriptionAr,
        String descriptionEn,
        BigDecimal price,
        BigDecimal salePrice,
        Integer stockQuantity,
        String sku,
        UUID categoryId,
        String categorySlug,
        Boolean active,
        Boolean featured,
        String metaTitle,
        String metaDescription,
        List<String> images,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
