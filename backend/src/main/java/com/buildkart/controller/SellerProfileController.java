package com.buildkart.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.buildkart.dto.SellerStatusDto;
import com.buildkart.enums.Role;
import com.buildkart.exception.ApiException;
import com.buildkart.repository.SellerProfileRepository;
import com.buildkart.repository.UserRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/seller/profile")
@PreAuthorize("hasRole('SELLER')")
public class SellerProfileController {
    private final SellerProfileRepository sellers; private final UserRepository users;
    public SellerProfileController(SellerProfileRepository sellers, UserRepository users) { this.sellers=sellers; this.users=users; }
    @GetMapping public SellerStatusDto status(@AuthenticationPrincipal UserDetails user) {
        var u=users.findByEmailIgnoreCase(user.getUsername()).filter(a->a.getRole()==Role.SELLER).orElseThrow(()->ApiException.notFound("Seller account not found."));
        var p=sellers.findByUserId(u.getId()).orElseThrow(()->ApiException.notFound("Seller profile not found."));
        return new SellerStatusDto(p.getBusinessName(),p.getCity(),p.getApprovalStatus());
    }
}
