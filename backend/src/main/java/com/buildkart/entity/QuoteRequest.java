package com.buildkart.entity;

import com.buildkart.enums.RequestStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "quote_request", indexes = {
    @Index(name = "idx_request_buyer", columnList = "buyer_id"),
    @Index(name = "idx_request_status", columnList = "status"),
    @Index(name = "idx_request_city", columnList = "delivery_city")
})
@Getter @Setter @NoArgsConstructor
public class QuoteRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "buyer_id", nullable = false) private AppUser buyer;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "category_id", nullable = false) private Category category;
    @Column(nullable = false, length = 180) private String materialName;
    @Column(nullable = false, precision = 14, scale = 3) private BigDecimal requestedQuantity;
    @Column(nullable = false, length = 30) private String unit;
    @Column(nullable = false, length = 100) private String deliveryCity;
    @Column(length = 300) private String deliveryAddress;
    @Column(length = 1500) private String additionalNotes;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private RequestStatus status = RequestStatus.OPEN;
    @Column(nullable = false, updatable = false) private Instant createdAt;
    @PrePersist void onCreate() { createdAt = Instant.now(); }
}
