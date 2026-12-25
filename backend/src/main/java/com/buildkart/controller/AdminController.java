package com.buildkart.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.buildkart.dto.*;
import com.buildkart.service.AdminService;
import com.buildkart.service.CategoryService;
import com.buildkart.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final AdminService admin; private final CategoryService categories; private final ProductService products;
    public AdminController(AdminService admin, CategoryService categories, ProductService products) { this.admin=admin; this.categories=categories; this.products=products; }
    @GetMapping("/dashboard") public AdminDashboardDto dashboard() { return admin.dashboard(); }
    @GetMapping("/users") public List<AdminUserDto> users() { return admin.users(); }
    @GetMapping("/products") public List<ProductDto> products() { return products.allForAdmin(); }
    @GetMapping("/sellers/pending") public List<SellerAdminDto> pendingSellers() { return admin.pendingSellers(); }
    @PutMapping("/sellers/{id}/approve") public SellerAdminDto approve(@PathVariable Long id) { return admin.approve(id); }
    @PutMapping("/sellers/{id}/reject") public SellerAdminDto reject(@PathVariable Long id) { return admin.reject(id); }
    @PutMapping("/users/{id}/status") public AdminUserDto status(@PathVariable Long id,@Valid @RequestBody UserStatusInput input) { return admin.setUserStatus(id,input.enabled()); }
    @GetMapping("/categories") public List<CategoryDto> allCategories() { return categories.all(); }
    @PostMapping("/categories") public CategoryDto createCategory(@Valid @RequestBody CategoryInput input) { return categories.create(input); }
    @PutMapping("/categories/{id}") public CategoryDto updateCategory(@PathVariable Long id,@Valid @RequestBody CategoryInput input) { return categories.update(id,input); }
    @DeleteMapping("/categories/{id}") public void deleteCategory(@PathVariable Long id) { categories.delete(id); }
}
