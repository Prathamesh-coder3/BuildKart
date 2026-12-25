package com.buildkart.dto;
import jakarta.validation.constraints.NotNull;
public record UserStatusInput(@NotNull Boolean enabled) {}
