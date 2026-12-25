package com.buildkart.repository;
import com.buildkart.entity.Quote;
import com.buildkart.enums.QuoteStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface QuoteRepository extends JpaRepository<Quote, Long> {
    List<Quote> findByRequestIdOrderByUnitPriceAsc(Long requestId);
    List<Quote> findBySellerEmailIgnoreCaseOrderByCreatedAtDesc(String email);
    Optional<Quote> findByIdAndSellerEmailIgnoreCase(Long id, String email);
    boolean existsByRequestIdAndSellerId(Long requestId, Long sellerId);
    long countByStatus(QuoteStatus status);
    long countByRequestId(Long requestId);
    long count();
}
