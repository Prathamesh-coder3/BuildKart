package com.buildkart.repository;
import com.buildkart.entity.SellerProfile;
import com.buildkart.enums.ApprovalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface SellerProfileRepository extends JpaRepository<SellerProfile, Long> {
    Optional<SellerProfile> findByUserId(Long userId);
    Optional<SellerProfile> findByUserEmailIgnoreCase(String email);
    List<SellerProfile> findByApprovalStatusOrderByIdAsc(ApprovalStatus status);
    long countByApprovalStatus(ApprovalStatus status);
}
