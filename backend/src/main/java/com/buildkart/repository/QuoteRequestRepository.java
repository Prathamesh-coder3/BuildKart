package com.buildkart.repository;
import com.buildkart.entity.QuoteRequest;
import com.buildkart.enums.RequestStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
public interface QuoteRequestRepository extends JpaRepository<QuoteRequest, Long> {
    List<QuoteRequest> findByBuyerEmailIgnoreCaseOrderByCreatedAtDesc(String email);
    List<QuoteRequest> findByStatusAndCategoryIdOrderByCreatedAtDesc(RequestStatus status, Long categoryId);
    List<QuoteRequest> findByStatusOrderByCreatedAtDesc(RequestStatus status);
    List<QuoteRequest> findByStatusInOrderByCreatedAtDesc(List<RequestStatus> statuses);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from QuoteRequest r where r.id = :id")
    Optional<QuoteRequest> findByIdForUpdate(@Param("id") Long id);
    long countByStatus(RequestStatus status);
}
