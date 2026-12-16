package com.stockmanager.service;

import com.stockmanager.dto.category.CategoryRequest;
import com.stockmanager.dto.category.CategoryResponse;
import com.stockmanager.entity.Category;
import com.stockmanager.exception.BusinessRuleException;
import com.stockmanager.exception.ResourceNotFoundException;
import com.stockmanager.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll() {
        return categoryRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse findById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con ID: " + id));
        return toResponse(category);
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        String cleanName = request.name().trim();
        if (categoryRepository.existsByNameIgnoreCase(cleanName)) {
            throw new BusinessRuleException("Ya existe una categoría con el nombre: " + cleanName);
        }

        Category parent = resolveParent(request.parentId(), null);
        Category category = new Category(cleanName, parent);

        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con ID: " + id));

        String newName = request.name().trim();
        if (!category.getName().equalsIgnoreCase(newName) && categoryRepository.existsByNameIgnoreCase(newName)) {
            throw new BusinessRuleException("Ya existe otra categoría con el nombre: " + newName);
        }

        Category parent = resolveParent(request.parentId(), id);

        category.setName(newName);
        category.setParent(parent);

        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public void delete(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Categoría no encontrada con ID: " + id);
        }
        categoryRepository.deleteById(id);
    }

    private Category resolveParent(Long parentId, Long currentCategoryId) {
        if (parentId == null) {
            return null;
        }
        if (currentCategoryId != null && parentId.equals(currentCategoryId)) {
            throw new BusinessRuleException("Una categoría no puede ser subcategoría de sí misma");
        }
        Category parent = categoryRepository.findById(parentId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría padre no encontrada con ID: " + parentId));

        Category ancestor = parent;
        while (ancestor != null) {
            if (currentCategoryId != null && ancestor.getId().equals(currentCategoryId)) {
                throw new BusinessRuleException("No se puede asignar una subcategoría descendiente como categoría padre");
            }
            ancestor = ancestor.getParent();
        }
        return parent;
    }

    private String buildFullPath(Category category) {
        if (category.getParent() == null) {
            return category.getName();
        }
        return buildFullPath(category.getParent()) + " > " + category.getName();
    }

    private CategoryResponse toResponse(Category category) {
        Category parent = category.getParent();
        List<CategoryResponse> children = category.getSubcategories()
                .stream()
                .map(this::toResponse)
                .toList();

        return new CategoryResponse(
                category.getId(),
                category.getName(),
                buildFullPath(category),
                parent != null ? parent.getId() : null,
                parent != null ? parent.getName() : null,
                children
        );
    }
}