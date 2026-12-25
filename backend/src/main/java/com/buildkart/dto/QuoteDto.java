package com.buildkart.dto;
import com.buildkart.enums.QuoteStatus;
import java.math.BigDecimal;
import java.time.Instant;
public record QuoteDto(Long id, Long requestId, Long sellerId, String sellerName, String businessName,
                       String sellerCity, Long productId, String productName, BigDecimal unitPrice,
                       BigDecimal requestedQuantity, BigDecimal materialTotal, BigDecimal deliveryCharge,
                       BigDecimal totalCost, int estimatedDeliveryDays, String description,
                       QuoteStatus status, Instant createdAt) {}
