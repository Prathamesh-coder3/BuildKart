package com.buildkart.service;

import com.buildkart.dto.CategoryDto;
import com.buildkart.dto.CategoryInput;
import com.buildkart.entity.Category;
import com.buildkart.exception.ApiException;
import com.buildkart.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

@Service
public class CategoryService {
    private final CategoryRepository categories;
    public CategoryService(CategoryRepository categories) { this.categories = categories; }
    @Transactional(readOnly=true) public List<CategoryDto> active() { return categories.findByActiveTrueOrderByNameAsc().stream().map(this::map).toList(); }
    @Transactional(readOnly=true) public List<CategoryDto> all() { return categories.findAll().stream().map(this::map).toList(); }
    @Transactional public CategoryDto create(CategoryInput input) {
        if (categories.existsByNameIgnoreCase(input.name().trim())) throw ApiException.conflict("A category with this name already exists.");
        Category c = new Category(); c.setName(input.name().trim()); c.setSlug(slug(input.name())); c.setDescription(input.description()); c.setActive(input.active() == null || input.active());
        return map(categories.save(c));
    }
    @Transactional public CategoryDto update(Long id, CategoryInput input) {
        Category c = categories.findById(id).orElseThrow(() -> ApiException.notFound("Category not found."));
        if (!c.getName().equalsIgnoreCase(input.name().trim()) && categories.existsByNameIgnoreCase(input.name().trim())) throw ApiException.conflict("A category with this name already exists.");
        c.setName(input.name().trim()); c.setSlug(slug(input.name())); c.setDescription(input.description()); if (input.active()!=null) c.setActive(input.active());
        return map(c);
    }
    @Transactional public void delete(Long id) {
        Category c = categories.findById(id).orElseThrow(() -> ApiException.notFound("Category not found."));
        c.setActive(false); // Keep historical products and requests linked to the category.
    }
    public CategoryDto map(Category c) { return new CategoryDto(c.getId(), c.getName(), c.getSlug(), c.getDescription(), c.isActive()); }
    private String slug(String value) { return Normalizer.normalize(value, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).trim().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", ""); }
}
