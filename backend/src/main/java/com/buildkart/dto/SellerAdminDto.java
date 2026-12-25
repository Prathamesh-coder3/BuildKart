package com.buildkart.dto;
import com.buildkart.enums.ApprovalStatus;
public record SellerAdminDto(Long id, Long userId, String fullName, String email, String phone,
                             String businessName, String description, String businessAddress,
                             String city, String state, ApprovalStatus approvalStatus) {}
