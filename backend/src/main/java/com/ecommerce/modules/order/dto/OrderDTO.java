package com.ecommerce.modules.order.dto;

import com.ecommerce.modules.order.entity.OrderStatus;
import com.ecommerce.modules.order.entity.PaymentStatus;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record OrderDTO(
        UUID id,
        String orderNumber,
        UUID userId,
        String customerName,
        OrderStatus status,
        BigDecimal totalAmount,
        PaymentStatus paymentStatus,
        String paymentMethod,
        String paymobOrderId,
        AddressDTO shippingAddress,
        String notes,
        List<OrderItemDTO> items,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public record AddressDTO(
            String fullName,
            String phone,
            String governorate,
            String city,
            String street
    ) {}

    public record OrderItemDTO(
            UUID productId,
            String productNameAr,
            Integer quantity,
            BigDecimal unitPrice,
            BigDecimal totalPrice
    ) {}
}
