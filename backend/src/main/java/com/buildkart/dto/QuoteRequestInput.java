package com.buildkart.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record QuoteRequestInput(
    @NotNull Long categoryId,
    @NotBlank @Size(max=180) String materialName,
    @NotNull @DecimalMin(value="0.001") BigDecimal requestedQuantity,
    @NotBlank @Size(max=30) String unit,
    @NotBlank @Size(max=100) String deliveryCity,
    @Size(max=300) String deliveryAddress,
    @Size(max=1500) String additionalNotes
) {}
