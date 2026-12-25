package com.buildkart.service;

import com.buildkart.dto.ProductDto;
import com.buildkart.dto.ProductInput;
import com.buildkart.entity.*;
import com.buildkart.enums.ApprovalStatus;
import com.buildkart.exception.ApiException;
import com.buildkart.repository.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {
    private final ProductRepository products; private final UserRepository users; private final CategoryRepository categories; private final SellerProfileRepository sellers;
    public ProductService(ProductRepository products, UserRepository users, CategoryRepository categories, SellerProfileRepository sellers) {
        this.products=products; this.users=users; this.categories=categories; this.sellers=sellers;
    }
    @Transactional(readOnly=true)
    public Page<ProductDto> search(String q, Long categoryId, String city, BigDecimal minPrice, BigDecimal maxPrice, int page, int size, String sort, String direction) {
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice)>0) throw ApiException.badRequest("Minimum price cannot exceed maximum price.");
        String sortField = switch (sort == null ? "createdAt" : sort) { case "price", "productName", "createdAt" -> sort; default -> "createdAt"; };
        Sort order = "asc".equalsIgnoreCase(direction) ? Sort.by(sortField).ascending() : Sort.by(sortField).descending();
        Pageable pageable = PageRequest.of(Math.max(page,0), Math.min(Math.max(size,1),50), order);
        return products.search(emptyToNull(q), categoryId, emptyToNull(city), minPrice, maxPrice, pageable).map(this::map);
    }
    @Transactional(readOnly=true) public ProductDto getPublic(Long id) {
        Product p=products.findPublicById(id).orElseThrow(()->ApiException.notFound("Product not found.")); return map(p);
    }
    @Transactional(readOnly=true) public List<ProductDto> myProducts(String email) { return products.findBySellerEmailIgnoreCaseOrderByCreatedAtDesc(email).stream().map(this::map).toList(); }
    @Transactional(readOnly=true) public List<ProductDto> allForAdmin() { return products.findAll(Sort.by(Sort.Direction.DESC,"createdAt")).stream().map(this::map).toList(); }
    @Transactional public ProductDto create(String email, ProductInput input) {
        AppUser seller=user(email); ensureApproved(seller);
        Category category=category(input.categoryId());
        Product p=new Product(); p.setSeller(seller); p.setCategory(category); apply(p,input); return map(products.save(p));
    }
    @Transactional public ProductDto update(String email, Long id, ProductInput input) {
        AppUser seller=user(email); ensureApproved(seller);
        Product p=products.findByIdAndSellerEmailIgnoreCase(id,email).orElseThrow(()->ApiException.notFound("Product not found in your store."));
        p.setCategory(category(input.categoryId())); apply(p,input); return map(p);
    }
    @Transactional public void delete(String email, Long id) {
        AppUser seller=user(email); ensureApproved(seller);
        Product p=products.findByIdAndSellerEmailIgnoreCase(id,email).orElseThrow(()->ApiException.notFound("Product not found in your store.")); p.setActive(false);
    }
    private void apply(Product p, ProductInput i) {
        p.setProductName(i.productName().trim()); p.setDescription(i.description().trim()); p.setBrand(i.brand()); p.setPrice(i.price());
        p.setUnit(i.unit().trim().toUpperCase()); p.setQuantity(i.quantity()); p.setMinimumOrderQuantity(i.minimumOrderQuantity()); p.setCity(i.city().trim());
        if (i.active()!=null) p.setActive(i.active());
        if (p.getMinimumOrderQuantity().compareTo(p.getQuantity())>0 && p.getQuantity().compareTo(BigDecimal.ZERO)>0)
            throw ApiException.badRequest("Minimum order quantity cannot exceed available stock.");
    }
    private Category category(Long id) { return categories.findById(id).filter(Category::isActive).orElseThrow(()->ApiException.badRequest("Select an active category.")); }
    private AppUser user(String email) { return users.findByEmailIgnoreCase(email).orElseThrow(()->ApiException.notFound("Account not found.")); }
    private void ensureApproved(AppUser user) {
        if (user.getRole()!=com.buildkart.enums.Role.SELLER) throw ApiException.forbidden("A seller account is required.");
        SellerProfile profile=sellers.findByUserId(user.getId()).orElseThrow(()->ApiException.forbidden("Seller profile is missing."));
        if (profile.getApprovalStatus()!=ApprovalStatus.APPROVED) throw ApiException.forbidden("Your seller account must be approved before managing products.");
    }
    private String emptyToNull(String s) { return s==null || s.isBlank()?null:s.trim(); }
    public ProductDto map(Product p) {
        String business=sellers.findByUserId(p.getSeller().getId()).map(SellerProfile::getBusinessName).orElse(p.getSeller().getFullName());
        return new ProductDto(p.getId(),p.getSeller().getId(),p.getSeller().getFullName(),business,p.getCategory().getId(),p.getCategory().getName(),
            p.getProductName(),p.getDescription(),p.getBrand(),p.getPrice(),p.getUnit(),p.getQuantity(),p.getMinimumOrderQuantity(),p.getCity(),p.isActive(),p.getCreatedAt());
    }
}
