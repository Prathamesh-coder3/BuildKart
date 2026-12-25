package com.buildkart.entity;

import com.buildkart.enums.ApprovalStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "seller_profile", indexes = @Index(name = "idx_seller_approval", columnList = "approval_status"))
@Getter @Setter @NoArgsConstructor
public class SellerProfile {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @OneToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "user_id", nullable = false, unique = true) private AppUser user;
    @Column(nullable = false, length = 160) private String businessName;
    @Column(length = 1000) private String description;
    @Column(nullable = false, length = 300) private String businessAddress;
    @Column(nullable = false, length = 100) private String city;
    @Column(nullable = false, length = 100) private String state;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private ApprovalStatus approvalStatus = ApprovalStatus.PENDING;
}
