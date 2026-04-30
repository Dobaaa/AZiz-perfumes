package com.ecommerce.modules.order.controller;

import com.ecommerce.modules.auth.entity.User;
import com.ecommerce.modules.order.dto.CreateOrderRequest;
import com.ecommerce.modules.order.dto.OrderDTO;
import com.ecommerce.modules.order.dto.UpdateOrderStatusRequest;
import com.ecommerce.modules.order.entity.OrderStatus;
import com.ecommerce.modules.order.service.OrderService;
import com.ecommerce.shared.response.ApiResponse;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/orders")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<OrderDTO>> createOrder(
            Authentication authentication,
            @Valid @RequestBody CreateOrderRequest request
    ) {
        User user = (User) authentication.getPrincipal();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(orderService.createOrder(user, request), "تم إنشاء الطلب بنجاح"));
    }

    @GetMapping("/orders")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<Page<OrderDTO>>> getMyOrders(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        User user = (User) authentication.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(orderService.getMyOrders(user, page, size)));
    }

    @GetMapping("/orders/{id}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<OrderDTO>> getOrderById(
            Authentication authentication,
            @PathVariable UUID id
    ) {
        User user = (User) authentication.getPrincipal();
        if (user.getRole().name().equals("ADMIN")) {
            return ResponseEntity.ok(ApiResponse.success(orderService.getOrderByIdForAdmin(id)));
        }
        return ResponseEntity.ok(ApiResponse.success(orderService.getMyOrderById(user, id)));
    }

    @GetMapping("/admin/orders")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Page<OrderDTO>>> getAdminOrders(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(name = "date_from", required = false) LocalDate dateFrom,
            @RequestParam(name = "date_to", required = false) LocalDate dateTo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        OffsetDateTime from = dateFrom == null ? null : dateFrom.atStartOfDay().atOffset(ZoneOffset.UTC);
        OffsetDateTime to = dateTo == null ? null : dateTo.plusDays(1).atStartOfDay().minusNanos(1).atOffset(ZoneOffset.UTC);
        return ResponseEntity.ok(ApiResponse.success(orderService.getAllOrders(status, from, to, page, size)));
    }

    @PatchMapping("/admin/orders/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<OrderDTO>> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateOrderStatusRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(orderService.updateStatus(id, request), "تم تحديث حالة الطلب"));
    }
}
