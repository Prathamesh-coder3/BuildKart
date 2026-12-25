package com.buildkart.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.buildkart.dto.ProductDto;
import com.buildkart.dto.ProductInput;
import com.buildkart.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/seller/products")
@PreAuthorize("hasRole('SELLER')")
public class SellerProductController {
    private final ProductService service;
    public SellerProductController(ProductService service) { this.service=service; }
    @GetMapping public List<ProductDto> mine(@AuthenticationPrincipal UserDetails user) { return service.myProducts(user.getUsername()); }
    @PostMapping public ProductDto create(@AuthenticationPrincipal UserDetails user, @Valid @RequestBody ProductInput input) { return service.create(user.getUsername(),input); }
    @PutMapping("/{id}") public ProductDto update(@AuthenticationPrincipal UserDetails user,@PathVariable Long id,@Valid @RequestBody ProductInput input) { return service.update(user.getUsername(),id,input); }
    @DeleteMapping("/{id}") public void delete(@AuthenticationPrincipal UserDetails user,@PathVariable Long id) { service.delete(user.getUsername(),id); }
}
