package com.ecommerce.modules.payment;

import com.ecommerce.modules.auth.entity.User;
import com.ecommerce.modules.order.entity.Order;
import com.ecommerce.modules.order.service.OrderService;
import com.ecommerce.modules.payment.dto.PaymobWebhookDTO;
import com.ecommerce.shared.response.ApiResponse;
import jakarta.validation.Valid;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/payment")
public class PaymentController {
    private final PaymobService paymobService;
    private final OrderService orderService;

    public PaymentController(PaymobService paymobService, OrderService orderService) {
        this.paymobService = paymobService;
        this.orderService = orderService;
    }

    @PostMapping("/initiate/{orderId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<Map<String, String>>> initiatePayment(
            Authentication authentication,
            @PathVariable UUID orderId
    ) {
        User user = (User) authentication.getPrincipal();
        Order order = orderService.getOrderForUser(orderId, user.getId());
        String iframeUrl = paymobService.initiatePayment(order);
        return ResponseEntity.ok(ApiResponse.success(Map.of("iframeUrl", iframeUrl), "تم إنشاء رابط الدفع"));
    }

    @PostMapping("/webhook")
    public ResponseEntity<ApiResponse<Void>> webhook(@Valid @RequestBody PaymobWebhookDTO payload) {
        paymobService.handleWebhook(payload);
        return ResponseEntity.ok(ApiResponse.success(null, "تمت معالجة إشعار الدفع"));
    }
}
