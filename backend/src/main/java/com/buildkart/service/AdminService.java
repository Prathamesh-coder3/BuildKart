package com.buildkart.service;

import com.buildkart.dto.*;
import com.buildkart.entity.SellerProfile;
import com.buildkart.enums.*;
import com.buildkart.exception.ApiException;
import com.buildkart.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class AdminService {
    private final UserRepository users; private final SellerProfileRepository sellers; private final ProductRepository products;
    private final QuoteRequestRepository requests; private final QuoteRepository quotes;
    public AdminService(UserRepository users, SellerProfileRepository sellers, ProductRepository products,
                        QuoteRequestRepository requests, QuoteRepository quotes) {
        this.users=users; this.sellers=sellers; this.products=products; this.requests=requests; this.quotes=quotes;
    }
    @Transactional(readOnly=true) public AdminDashboardDto dashboard() {
        return new AdminDashboardDto(users.count(),users.countByRole(Role.BUYER),users.countByRole(Role.SELLER),
            sellers.countByApprovalStatus(ApprovalStatus.PENDING),products.count(),requests.countByStatus(RequestStatus.OPEN)+requests.countByStatus(RequestStatus.QUOTED),quotes.count());
    }
    @Transactional(readOnly=true) public List<AdminUserDto> users() {
        return users.findAllByOrderByCreatedAtDesc().stream().map(u->new AdminUserDto(u.getId(),u.getFullName(),u.getEmail(),u.getPhone(),u.getRole(),u.isEnabled())).toList();
    }
    @Transactional(readOnly=true) public List<SellerAdminDto> pendingSellers() {
        return sellers.findByApprovalStatusOrderByIdAsc(ApprovalStatus.PENDING).stream().map(this::map).toList();
    }
    @Transactional public SellerAdminDto approve(Long id) {
        SellerProfile profile=sellers.findById(id).orElseThrow(()->ApiException.notFound("Seller profile not found."));
        if (profile.getApprovalStatus()!=ApprovalStatus.PENDING) throw ApiException.conflict("This seller application has already been reviewed.");
        profile.setApprovalStatus(ApprovalStatus.APPROVED); return map(profile);
    }
    @Transactional public SellerAdminDto reject(Long id) {
        SellerProfile profile=sellers.findById(id).orElseThrow(()->ApiException.notFound("Seller profile not found."));
        if (profile.getApprovalStatus()!=ApprovalStatus.PENDING) throw ApiException.conflict("This seller application has already been reviewed.");
        profile.setApprovalStatus(ApprovalStatus.REJECTED); return map(profile);
    }
    @Transactional public AdminUserDto setUserStatus(Long id, boolean enabled) {
        var user=users.findById(id).orElseThrow(()->ApiException.notFound("User not found."));
        if (user.getRole()==Role.ADMIN && !enabled) throw ApiException.badRequest("An administrator account cannot be disabled here.");
        user.setEnabled(enabled); return new AdminUserDto(user.getId(),user.getFullName(),user.getEmail(),user.getPhone(),user.getRole(),user.isEnabled());
    }
    private SellerAdminDto map(SellerProfile p) {
        var u=p.getUser(); return new SellerAdminDto(p.getId(),u.getId(),u.getFullName(),u.getEmail(),u.getPhone(),p.getBusinessName(),p.getDescription(),p.getBusinessAddress(),p.getCity(),p.getState(),p.getApprovalStatus());
    }
}
