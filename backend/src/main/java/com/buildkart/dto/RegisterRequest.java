package com.buildkart.dto;

import com.buildkart.enums.Role;
import jakarta.validation.constraints.*;

public record RegisterRequest(
    @NotBlank @Size(max=120) String fullName,
    @NotBlank @Email @Size(max=180) String email,
    @NotBlank @Pattern(regexp="^[+0-9][0-9 ()-]{7,19}$", message="Enter a valid phone number") String phone,
    @NotBlank @Size(min=8, max=72) String password,
    @NotNull Role accountType,
    @Size(max=160) String businessName,
    @Size(max=1000) String description,
    @Size(max=300) String businessAddress,
    @Size(max=100) String city,
    @Size(max=100) String state
) {}
