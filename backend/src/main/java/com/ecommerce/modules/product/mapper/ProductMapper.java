package com.ecommerce.modules.product.mapper;

import com.ecommerce.modules.product.dto.ProductCreateRequest;
import com.ecommerce.modules.product.dto.ProductDTO;
import com.ecommerce.modules.product.dto.ProductUpdateRequest;
import com.ecommerce.modules.product.entity.Product;
import com.ecommerce.modules.product.entity.ProductImage;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categorySlug", source = "category.slug")
    @Mapping(target = "images", expression = "java(mapImageUrls(product.getImages()))")
    ProductDTO toDto(Product product);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "slug", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Product toEntity(ProductCreateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "slug", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(ProductUpdateRequest request, @MappingTarget Product product);

    default List<String> mapImageUrls(List<ProductImage> images) {
        if (images == null) {
            return List.of();
        }
        return images.stream().map(ProductImage::getImageUrl).toList();
    }
}
