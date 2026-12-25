package com.buildkart.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record ProductInput(
    @NotNull Long categoryId,
    @NotBlank @Size(max=180) String productName,
    @NotBlank @Size(max=2000) String description,
    @Size(max=120) String brand,
    @NotNull @DecimalMin(value="0.01") BigDecimal price,
    @NotBlank @Size(max=30) String unit,
    @NotNull @DecimalMin(value="0.000") BigDecimal quantity,
    @NotNull @DecimalMin(value="0.001") BigDecimal minimumOrderQuantity,
    @NotBlank @Size(max=100) String city,
    Boolean active
) {}
