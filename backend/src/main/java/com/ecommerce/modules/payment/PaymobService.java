package com.ecommerce.modules.payment;

import com.ecommerce.modules.order.entity.Order;
import com.ecommerce.modules.order.service.OrderService;
import com.ecommerce.modules.payment.dto.PaymobWebhookDTO;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.Map;
import java.util.AbstractMap.SimpleEntry;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PaymobService {
    private final WebClient webClient;
    private final OrderService orderService;
    private final String apiKey;
    private final String integrationId;
    private final String iframeId;
    private final String hmacSecret;

    public PaymobService(
            OrderService orderService,
            @Value("${paymob.api-key:}") String apiKey,
            @Value("${paymob.integration-id:}") String integrationId,
            @Value("${paymob.iframe-id:}") String iframeId,
            @Value("${paymob.hmac-secret:}") String hmacSecret
    ) {
        this.orderService = orderService;
        this.apiKey = apiKey;
        this.integrationId = integrationId;
        this.iframeId = iframeId;
        this.hmacSecret = hmacSecret;
        this.webClient = WebClient.builder()
                .baseUrl("https://accept.paymob.com/api")
                .build();
    }

    public String initiatePayment(Order order) {
        if (apiKey.isBlank() || integrationId.isBlank() || iframeId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "إعدادات Paymob غير مكتملة");
        }

        String authToken = getAuthToken();
        String paymobOrderId = createPaymobOrder(authToken, order.getOrderNumber(), order.getTotalAmount());
        String paymentToken = createPaymentKey(authToken, paymobOrderId, order.getTotalAmount(), order.getUser().getEmail());

        orderService.savePaymobRefs(order.getId(), paymobOrderId, paymentToken);
        return "https://accept.paymob.com/api/acceptance/iframes/" + iframeId + "?payment_token=" + paymentToken;
    }

    public void handleWebhook(PaymobWebhookDTO dto) {
        if (!verifyHmac(dto)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "HMAC غير صالح");
        }
        orderService.markPaymentResult(dto.paymobOrderId(), dto.success());
    }

    private String getAuthToken() {
        Map<String, Object> response = webClient.post()
                .uri("/auth/tokens")
                .bodyValue(Map.of("api_key", apiKey))
                .retrieve()
                .bodyToMono(Map.class)
                .block();
        if (response == null || response.get("token") == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "تعذر الحصول على Paymob auth token");
        }
        return response.get("token").toString();
    }

    private String createPaymobOrder(String authToken, String merchantOrderId, BigDecimal totalAmount) {
        Map<String, Object> response = webClient.post()
                .uri("/ecommerce/orders")
                .bodyValue(Map.of(
                        "auth_token", authToken,
                        "delivery_needed", false,
                        "amount_cents", toCents(totalAmount),
                        "currency", "EGP",
                        "merchant_order_id", merchantOrderId,
                        "items", new Object[] {}
                ))
                .retrieve()
                .bodyToMono(Map.class)
                .block();
        if (response == null || response.get("id") == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "تعذر إنشاء Paymob order");
        }
        return String.valueOf(response.get("id"));
    }

    private String createPaymentKey(String authToken, String paymobOrderId, BigDecimal totalAmount, String email) {
        Map<String, Object> response = webClient.post()
                .uri("/acceptance/payment_keys")
                .bodyValue(Map.of(
                        "auth_token", authToken,
                        "amount_cents", toCents(totalAmount),
                        "expiration", 3600,
                        "order_id", Long.parseLong(paymobOrderId),
                        "billing_data", Map.ofEntries(
                                new SimpleEntry<>("apartment", "NA"),
                                new SimpleEntry<>("email", email == null ? "unknown@example.com" : email),
                                new SimpleEntry<>("floor", "NA"),
                                new SimpleEntry<>("first_name", "Ecommerce"),
                                new SimpleEntry<>("street", "NA"),
                                new SimpleEntry<>("building", "NA"),
                                new SimpleEntry<>("phone_number", "01000000000"),
                                new SimpleEntry<>("shipping_method", "NA"),
                                new SimpleEntry<>("postal_code", "NA"),
                                new SimpleEntry<>("city", "Cairo"),
                                new SimpleEntry<>("country", "EG"),
                                new SimpleEntry<>("last_name", "User"),
                                new SimpleEntry<>("state", "Cairo")
                        ),
                        "currency", "EGP",
                        "integration_id", Integer.parseInt(integrationId),
                        "lock_order_when_paid", true
                ))
                .retrieve()
                .bodyToMono(Map.class)
                .block();
        if (response == null || response.get("token") == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "تعذر إنشاء payment key");
        }
        return response.get("token").toString();
    }

    private boolean verifyHmac(PaymobWebhookDTO dto) {
        if (hmacSecret == null || hmacSecret.isBlank()) {
            return false;
        }
        String payload = dto.paymobOrderId() + "|" + dto.success() + "|" + dto.amountCents() + "|" + dto.currency();
        String calculated = hmacSha512Hex(payload, hmacSecret);
        return calculated.equalsIgnoreCase(dto.hmac());
    }

    private String hmacSha512Hex(String payload, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA512");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA512"));
            byte[] digest = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "فشل في التحقق من HMAC");
        }
    }

    private long toCents(BigDecimal amount) {
        return amount.movePointRight(2).longValueExact();
    }
}
