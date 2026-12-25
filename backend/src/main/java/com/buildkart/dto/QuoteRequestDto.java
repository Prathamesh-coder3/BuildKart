package com.buildkart.dto;
import com.buildkart.enums.RequestStatus;
import java.math.BigDecimal;
import java.time.Instant;
public record QuoteRequestDto(Long id, Long buyerId, String buyerName, Long categoryId, String categoryName,
                              String materialName, BigDecimal requestedQuantity, String unit, String deliveryCity,
                              String deliveryAddress, String additionalNotes, RequestStatus status,
                              long quoteCount, Instant createdAt) {}
