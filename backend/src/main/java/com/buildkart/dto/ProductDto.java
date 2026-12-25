package com.buildkart.dto;
import java.math.BigDecimal;
import java.time.Instant;
public record ProductDto(Long id, Long sellerId, String sellerName, String businessName, Long categoryId,
                         String categoryName, String productName, String description, String brand,
                         BigDecimal price, String unit, BigDecimal quantity, BigDecimal minimumOrderQuantity,
                         String city, boolean active, Instant createdAt) {}
