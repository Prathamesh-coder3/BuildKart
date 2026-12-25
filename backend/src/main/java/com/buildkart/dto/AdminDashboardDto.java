package com.buildkart.dto;
public record AdminDashboardDto(long totalUsers, long totalBuyers, long totalSellers, long pendingSellerApprovals,
                                long totalProducts, long totalOpenRequests, long totalQuotations) {}
