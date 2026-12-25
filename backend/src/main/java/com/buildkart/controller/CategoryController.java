package com.buildkart.controller;
import com.buildkart.dto.CategoryDto;
import com.buildkart.service.CategoryService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    private final CategoryService service;
    public CategoryController(CategoryService service) { this.service=service; }
    @GetMapping public List<CategoryDto> all() { return service.active(); }
}
