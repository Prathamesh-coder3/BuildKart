package com.buildkart.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
public record ProfileUpdateInput(
    @NotBlank @Size(max=120) String fullName,
    @NotBlank @Pattern(regexp="^[+0-9][0-9 ()-]{7,19}$", message="Enter a valid phone number") String phone
) {}
