package com.GoldFin.goldfin.service;

import com.GoldFin.goldfin.dto.inventory.CategoryRequest;
import com.GoldFin.goldfin.dto.inventory.CategoryResponse;
import com.GoldFin.goldfin.entity.Category;
import com.GoldFin.goldfin.exception.DuplicateResourceException;
import com.GoldFin.goldfin.exception.ResourceNotFoundException;
import com.GoldFin.goldfin.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * CRUD operations for jewellery {@link Category} entities.
 */
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final AuditService auditService;

    public CategoryService(CategoryRepository categoryRepository, AuditService auditService) {
        this.categoryRepository = categoryRepository;
        this.auditService = auditService;
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        if (categoryRepository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateResourceException("Category already exists with name '" + request.name() + "'");
        }
        Category category = new Category();
        apply(category, request);
        category.setActive(true);
        Category saved = categoryRepository.save(category);
        auditService.log("CREATE", "Category", saved.getId(), "Created category " + saved.getName());
        return toResponse(saved);
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = findEntity(id);
        categoryRepository.findByNameIgnoreCase(request.name())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Category already exists with name '" + request.name() + "'");
                });
        apply(category, request);
        Category saved = categoryRepository.save(category);
        auditService.log("UPDATE", "Category", saved.getId(), "Updated category " + saved.getName());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public CategoryResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> list() {
        return categoryRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public void delete(Long id) {
        Category category = findEntity(id);
        categoryRepository.delete(category);
        auditService.log("DELETE", "Category", id, "Deleted category " + category.getName());
    }

    private Category findEntity(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
    }

    private void apply(Category category, CategoryRequest request) {
        category.setName(request.name());
        category.setDescription(request.description());
        if (request.parentId() != null) {
            Category parent = categoryRepository.findById(request.parentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.parentId()));
            category.setParent(parent);
        } else {
            category.setParent(null);
        }
    }

    private CategoryResponse toResponse(Category category) {
        Category parent = category.getParent();
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription(),
                parent == null ? null : parent.getId(),
                parent == null ? null : parent.getName(),
                category.isActive());
    }
}
