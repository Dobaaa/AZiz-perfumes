package com.ecommerce.modules.product.repository;

import com.ecommerce.modules.product.entity.Product;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, UUID> {
    Optional<Product> findBySlugAndActiveTrue(String slug);

    @Query(
            value = """
                    SELECT p.*
                    FROM products p
                    JOIN categories c ON c.id = p.category_id
                    WHERE p.is_active = true
                      AND c.slug = :categorySlug
                    """,
            countQuery = """
                    SELECT COUNT(*)
                    FROM products p
                    JOIN categories c ON c.id = p.category_id
                    WHERE p.is_active = true
                      AND c.slug = :categorySlug
                    """,
            nativeQuery = true
    )
    Page<Product> findByCategorySlugWithPagination(@Param("categorySlug") String categorySlug, Pageable pageable);

    @Query("""
            SELECT p
            FROM Product p
            WHERE p.active = true
              AND (
                    LOWER(p.nameAr) LIKE LOWER(CONCAT('%', :query, '%'))
                    OR LOWER(p.nameEn) LIKE LOWER(CONCAT('%', :query, '%'))
              )
            """)
    Page<Product> searchByNameArOrNameEn(@Param("query") String query, Pageable pageable);

    Page<Product> findByActiveTrue(Pageable pageable);

    List<Product> findTop12ByActiveTrueAndFeaturedTrueOrderByCreatedAtDesc();

    boolean existsBySlug(String slug);

    boolean existsBySlugAndIdNot(String slug, UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Product p WHERE p.id IN :ids")
    List<Product> findAllByIdInForUpdate(@Param("ids") List<UUID> ids);
}
