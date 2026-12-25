package com.buildkart.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record QuoteInput(
    @NotNull Long productId,
    @NotNull @DecimalMin(value="0.01") BigDecimal unitPrice,
    @NotNull @DecimalMin(value="0.00") BigDecimal deliveryCharge,
    @Min(1) @Max(365) int estimatedDeliveryDays,
    @Size(max=1000) String description
) {}
