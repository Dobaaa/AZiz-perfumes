package com.ecommerce.modules.payment.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

public record PaymobWebhookDTO(
        @JsonProperty("hmac")
        String hmac,
        @JsonProperty("paymob_order_id")
        String paymobOrderId,
        @JsonProperty("success")
        boolean success,
        @JsonProperty("amount_cents")
        long amountCents,
        @JsonProperty("currency")
        String currency
) {
    public BigDecimal amountInPounds() {
        return BigDecimal.valueOf(amountCents).movePointLeft(2);
    }
}
