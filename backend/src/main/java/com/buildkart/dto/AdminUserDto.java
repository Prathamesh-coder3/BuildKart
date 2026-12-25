package com.buildkart.dto;
import com.buildkart.enums.Role;
public record AdminUserDto(Long id, String fullName, String email, String phone, Role role, boolean enabled) {}
