package com.buildkart.controller;

import com.buildkart.dto.ProductDto;
import com.buildkart.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService service;
    public ProductController(ProductService service) { this.service=service; }
    @GetMapping public Page<ProductDto> search(@RequestParam(required=false) String q,
        @RequestParam(required=false) Long categoryId, @RequestParam(required=false) String city,
        @RequestParam(required=false) BigDecimal minPrice, @RequestParam(required=false) BigDecimal maxPrice,
        @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="12") int size,
        @RequestParam(defaultValue="createdAt") String sort, @RequestParam(defaultValue="desc") String direction) {
        return service.search(q,categoryId,city,minPrice,maxPrice,page,size,sort,direction);
    }
    @GetMapping("/{id}") public ProductDto get(@PathVariable Long id) { return service.getPublic(id); }
}
