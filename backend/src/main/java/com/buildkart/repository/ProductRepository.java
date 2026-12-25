package com.buildkart.repository;
import com.buildkart.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
public interface ProductRepository extends JpaRepository<Product, Long> {
    @Query("select p from Product p join p.category c join p.seller seller " +
        "join SellerProfile sp on sp.user = seller " +
        "where p.active = true and c.active = true and seller.enabled = true " +
        "and sp.approvalStatus = com.buildkart.enums.ApprovalStatus.APPROVED " +
        "and (:q is null or lower(p.productName) like lower(concat('%', :q, '%')) or lower(coalesce(p.brand,'')) like lower(concat('%', :q, '%'))) " +
        "and (:categoryId is null or c.id = :categoryId) " +
        "and (:city is null or lower(p.city) = lower(:city)) " +
        "and (:minPrice is null or p.price >= :minPrice) " +
        "and (:maxPrice is null or p.price <= :maxPrice)")
    Page<Product> search(@Param("q") String q, @Param("categoryId") Long categoryId,
                         @Param("city") String city, @Param("minPrice") BigDecimal minPrice,
                         @Param("maxPrice") BigDecimal maxPrice, Pageable pageable);
    List<Product> findBySellerEmailIgnoreCaseOrderByCreatedAtDesc(String email);
    Optional<Product> findByIdAndSellerEmailIgnoreCase(Long id, String email);
    @Query("select p from Product p join p.category c join p.seller seller join SellerProfile sp on sp.user = seller " +
        "where p.id = :id and p.active = true and c.active = true and seller.enabled = true " +
        "and sp.approvalStatus = com.buildkart.enums.ApprovalStatus.APPROVED")
    Optional<Product> findPublicById(@Param("id") Long id);
    long countByActiveTrue();
    List<Product> findTop8ByActiveTrueOrderByCreatedAtDesc();
}
