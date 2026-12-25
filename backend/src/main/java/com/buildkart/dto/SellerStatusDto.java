package com.buildkart.dto;
import com.buildkart.enums.ApprovalStatus;
public record SellerStatusDto(String businessName, String city, ApprovalStatus approvalStatus) {}
