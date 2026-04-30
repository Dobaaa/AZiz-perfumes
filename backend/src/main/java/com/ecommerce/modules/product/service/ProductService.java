package com.ecommerce.modules.product.service;

import com.ecommerce.modules.category.entity.Category;
import com.ecommerce.modules.product.dto.ProductCreateRequest;
import com.ecommerce.modules.product.dto.ProductDTO;
import com.ecommerce.modules.product.dto.ProductUpdateRequest;
import com.ecommerce.modules.product.entity.Product;
import com.ecommerce.modules.product.entity.ProductImage;
import com.ecommerce.modules.product.mapper.ProductMapper;
import com.ecommerce.modules.product.repository.ProductRepository;
import com.ecommerce.shared.util.SlugUtil;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final EntityManager entityManager;

    public ProductService(ProductRepository productRepository, ProductMapper productMapper, EntityManager entityManager) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
        this.entityManager = entityManager;
    }

    @Cacheable(cacheNames = "products", key = "'p:'+ #page + ':s:' + #size + ':c:' + (#category == null ? '' : #category) + ':q:' + (#search == null ? '' : #search) + ':o:' + (#sort == null ? '' : #sort)")
    @Transactional(readOnly = true)
    public Page<ProductDTO> getProducts(int page, int size, String category, String search, String sort) {
        Pageable pageable = PageRequest.of(page, size, resolveSort(sort));
        Page<Product> productsPage;

        if (category != null && !category.isBlank()) {
            productsPage = productRepository.findByCategorySlugWithPagination(category, pageable);
        } else if (search != null && !search.isBlank()) {
            productsPage = productRepository.searchByNameArOrNameEn(search, pageable);
        } else {
            productsPage = productRepository.findByActiveTrue(pageable);
        }

        return productsPage.map(productMapper::toDto);
    }

    @Cacheable(cacheNames = "productBySlug", key = "#slug")
    @Transactional(readOnly = true)
    public ProductDTO getProductBySlug(String slug) {
        Product product = productRepository.findBySlugAndActiveTrue(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "المنتج غير موجود"));
        return productMapper.toDto(product);
    }

    @Cacheable(cacheNames = "featuredProducts", key = "'all'")
    @Transactional(readOnly = true)
    public List<ProductDTO> getFeaturedProducts() {
        return productRepository.findTop12ByActiveTrueAndFeaturedTrueOrderByCreatedAtDesc()
                .stream()
                .map(productMapper::toDto)
                .toList();
    }

    @Transactional
    @CacheEvict(cacheNames = {"products", "productBySlug", "featuredProducts"}, allEntries = true)
    public ProductDTO createProduct(ProductCreateRequest request) {
        Product product = productMapper.toEntity(request);
        product.setCategory(entityManager.getReference(Category.class, request.categoryId()));
        product.setSlug(generateUniqueSlug(request.nameAr(), null));
        product.setActive(Boolean.TRUE.equals(request.active()));
        product.setFeatured(Boolean.TRUE.equals(request.featured()));
        upsertImages(product, request.images());
        return productMapper.toDto(productRepository.save(product));
    }

    @Transactional
    @CacheEvict(cacheNames = {"products", "productBySlug", "featuredProducts"}, allEntries = true)
    public ProductDTO updateProduct(UUID id, ProductUpdateRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "المنتج غير موجود"));

        productMapper.updateEntity(request, product);
        product.setCategory(entityManager.getReference(Category.class, request.categoryId()));
        product.setSlug(generateUniqueSlug(request.nameAr(), product.getId()));
        product.setActive(Boolean.TRUE.equals(request.active()));
        product.setFeatured(Boolean.TRUE.equals(request.featured()));
        upsertImages(product, request.images());
        return productMapper.toDto(productRepository.save(product));
    }

    @Transactional
    @CacheEvict(cacheNames = {"products", "productBySlug", "featuredProducts"}, allEntries = true)
    public void deleteProduct(UUID id) {
        if (!productRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "المنتج غير موجود");
        }
        productRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public void validateStockOrThrow(UUID productId, int quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "المنتج غير موجود"));
        if (!Boolean.TRUE.equals(product.getActive()) || product.getStockQuantity() < quantity) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "المخزون غير كاف لهذا المنتج");
        }
    }

    private Sort resolveSort(String sort) {
        if (sort == null || sort.isBlank()) {
            return Sort.by(Sort.Direction.DESC, "createdAt");
        }
        return switch (sort.toLowerCase(Locale.ROOT)) {
            case "price_asc" -> Sort.by(Sort.Direction.ASC, "price");
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "price");
            case "name_asc" -> Sort.by(Sort.Direction.ASC, "nameAr");
            case "name_desc" -> Sort.by(Sort.Direction.DESC, "nameAr");
            default -> Sort.by(Sort.Direction.DESC, "createdAt");
        };
    }

    private String generateUniqueSlug(String nameAr, UUID existingId) {
        String baseSlug = SlugUtil.slugify(nameAr);
        if (baseSlug.isBlank()) {
            baseSlug = "product";
        }
        String candidate = baseSlug;
        int suffix = 1;
        while (slugExists(candidate, existingId)) {
            candidate = baseSlug + "-" + suffix;
            suffix++;
        }
        return candidate;
    }

    private boolean slugExists(String slug, UUID existingId) {
        if (existingId == null) {
            return productRepository.existsBySlug(slug);
        }
        return productRepository.existsBySlugAndIdNot(slug, existingId);
    }

    private void upsertImages(Product product, List<String> imageUrls) {
        product.getImages().clear();
        if (imageUrls == null || imageUrls.isEmpty()) {
            return;
        }

        List<String> cleaned = imageUrls.stream()
                .filter(url -> url != null && !url.isBlank())
                .distinct()
                .toList();

        for (int i = 0; i < cleaned.size(); i++) {
            ProductImage image = new ProductImage();
            image.setProduct(product);
            image.setImageUrl(cleaned.get(i));
            image.setDisplayOrder(i);
            image.setPrimary(i == 0);
            product.getImages().add(image);
        }
    }
}
