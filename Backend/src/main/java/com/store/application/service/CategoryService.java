package com.store.application.service;

import com.store.application.dto.request.CategoryRequest;
import com.store.application.dto.response.CategoryResponse;
import com.store.application.dto.response.PageResponse;
import com.store.application.mapper.CategoryMapper;
import com.store.common.exception.DuplicateResourceException;
import com.store.common.exception.ResourceNotFoundException;
import com.store.common.exception.ValidationException;
import com.store.domain.entity.Category;
import com.store.domain.repository.CategoryRepository;
import com.store.domain.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for Category entity operations
 * Handles hierarchical category management with parent-child relationships
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CategoryMapper categoryMapper;

    /**
     * Create new category
     * @param request Category creation request
     * @return Created category response
     * @throws DuplicateResourceException if slug already exists
     * @throws ResourceNotFoundException if parent category not found
     */
    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        log.info("Creating new category: {}", request.getName());

        // Validate slug uniqueness
        if (categoryRepository.existsBySlug(request.getSlug())) {
            log.warn("Category creation failed: Slug already exists - {}", request.getSlug());
            throw new DuplicateResourceException("Category", "slug", request.getSlug());
        }

        // Map DTO to entity
        Category category = categoryMapper.toEntity(request);

        // Set parent category if provided
        if (request.getParentId() != null) {
            Category parent = categoryRepository.findById(request.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getParentId()));
            
            // Validate parent is active
            if (!parent.getIsActive()) {
                throw new ValidationException("Cannot create category under inactive parent");
            }
            
            category.setParent(parent);
            log.debug("Set parent category: {} for new category: {}", parent.getName(), request.getName());
        }

        // Save category
        Category savedCategory = categoryRepository.save(category);
        log.info("Category created successfully with ID: {}", savedCategory.getId());

        CategoryResponse response = categoryMapper.toResponse(savedCategory);
        
        // Set product count (0 for new category)
        response.setProductCount(0L);
        
        return response;
    }

    /**
     * Get category by ID
     * @param categoryId Category ID
     * @return Category response with product count
     * @throws ResourceNotFoundException if category not found
     */
    public CategoryResponse getCategoryById(Long categoryId) {
        log.debug("Fetching category by ID: {}", categoryId);
        
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", categoryId));
        
        CategoryResponse response = categoryMapper.toResponse(category);
        
        // Set product count
        response.setProductCount(productRepository.countByCategoryId(categoryId));
        
        return response;
    }

    /**
     * Get category by slug
     * @param slug Category slug
     * @return Category response
     * @throws ResourceNotFoundException if category not found
     */
    public CategoryResponse getCategoryBySlug(String slug) {
        log.debug("Fetching category by slug: {}", slug);
        
        Category category = categoryRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "slug", slug));
        
        CategoryResponse response = categoryMapper.toResponse(category);
        response.setProductCount(productRepository.countByCategoryId(category.getId()));
        
        return response;
    }

    /**
     * Get all categories with pagination
     * @param pageable Pagination parameters
     * @return Page of category responses
     */
    public PageResponse<CategoryResponse> getAllCategories(Pageable pageable) {
        log.debug("Fetching all categories - Page: {}, Size: {}", 
                  pageable.getPageNumber(), pageable.getPageSize());
        
        Page<Category> categories = categoryRepository.findAll(pageable);
        Page<CategoryResponse> categoryResponses = categories.map(category -> {
            CategoryResponse response = categoryMapper.toResponse(category);
            response.setProductCount(productRepository.countByCategoryId(category.getId()));
            return response;
        });
        
        return PageResponse.of(categoryResponses);
    }

    /**
     * Get all active categories with pagination
     * @param pageable Pagination parameters
     * @return Page of active category responses
     */
    public PageResponse<CategoryResponse> getActiveCategories(Pageable pageable) {
        log.debug("Fetching active categories - Page: {}", pageable.getPageNumber());
        
        Page<Category> categories = categoryRepository.findByIsActive(true, pageable);
        Page<CategoryResponse> categoryResponses = categories.map(category -> {
            CategoryResponse response = categoryMapper.toResponse(category);
            response.setProductCount(productRepository.countByCategoryId(category.getId()));
            return response;
        });
        
        return PageResponse.of(categoryResponses);
    }

    /**
     * Get all root categories (no parent)
     * @return List of root category responses
     */
    public List<CategoryResponse> getRootCategories() {
        log.debug("Fetching root categories");
        
        List<Category> categories = categoryRepository.findRootCategories();
        
        return categories.stream()
                .map(category -> {
                    CategoryResponse response = categoryMapper.toResponse(category);
                    response.setProductCount(productRepository.countByCategoryId(category.getId()));
                    return response;
                })
                .collect(Collectors.toList());
    }

    /**
     * Get child categories of a parent
     * @param parentId Parent category ID
     * @return List of child category responses
     * @throws ResourceNotFoundException if parent category not found
     */
    public List<CategoryResponse> getChildCategories(Long parentId) {
        log.debug("Fetching child categories for parent ID: {}", parentId);
        
        // Verify parent exists
        if (!categoryRepository.existsById(parentId)) {
            throw new ResourceNotFoundException("Category", "id", parentId);
        }
        
        List<Category> categories = categoryRepository.findByParentId(parentId);
        
        return categories.stream()
                .map(category -> {
                    CategoryResponse response = categoryMapper.toResponse(category);
                    response.setProductCount(productRepository.countByCategoryId(category.getId()));
                    return response;
                })
                .collect(Collectors.toList());
    }

    /**
     * Search categories by name
     * @param name Search keyword
     * @param pageable Pagination parameters
     * @return Page of matching category responses
     */
    public PageResponse<CategoryResponse> searchCategories(String name, Pageable pageable) {
        log.debug("Searching categories with name: '{}' - Page: {}", name, pageable.getPageNumber());
        
        Page<Category> categories = categoryRepository.searchByName(name, pageable);
        Page<CategoryResponse> categoryResponses = categories.map(category -> {
            CategoryResponse response = categoryMapper.toResponse(category);
            response.setProductCount(productRepository.countByCategoryId(category.getId()));
            return response;
        });
        
        return PageResponse.of(categoryResponses);
    }

    /**
     * Update category
     * @param categoryId Category ID
     * @param request Updated category data
     * @return Updated category response
     * @throws ResourceNotFoundException if category not found
     * @throws DuplicateResourceException if new slug already exists
     */
    @Transactional
    public CategoryResponse updateCategory(Long categoryId, CategoryRequest request) {
        log.info("Updating category ID: {}", categoryId);
        
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", categoryId));

        // Check slug uniqueness if changed
        if (!category.getSlug().equals(request.getSlug()) && 
            categoryRepository.existsBySlug(request.getSlug())) {
            throw new DuplicateResourceException("Category", "slug", request.getSlug());
        }

        // Update parent if changed
        if (request.getParentId() != null && 
            (category.getParent() == null || !category.getParent().getId().equals(request.getParentId()))) {
            
            // Prevent self-referencing
            if (request.getParentId().equals(categoryId)) {
                throw new ValidationException("Category cannot be its own parent");
            }
            
            Category parent = categoryRepository.findById(request.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getParentId()));
            
            // Prevent circular reference (category ? parent ? category)
            if (parent.getParent() != null && parent.getParent().getId().equals(categoryId)) {
                throw new ValidationException("Circular parent-child relationship detected");
            }
            
            category.setParent(parent);
        } else if (request.getParentId() == null) {
            category.setParent(null);  // Convert to root category
        }

        // Update other fields
        categoryMapper.updateEntityFromRequest(request, category);
        
        Category updatedCategory = categoryRepository.save(category);
        log.info("Category updated successfully: {}", updatedCategory.getName());
        
        CategoryResponse response = categoryMapper.toResponse(updatedCategory);
        response.setProductCount(productRepository.countByCategoryId(categoryId));
        
        return response;
    }

    /**
     * Delete category (soft delete by deactivating)
     * @param categoryId Category ID
     * @throws ResourceNotFoundException if category not found
     * @throws ValidationException if category has active child categories
     */
    @Transactional
    public void deleteCategory(Long categoryId) {
        log.info("Deleting (deactivating) category ID: {}", categoryId);
        
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", categoryId));

        // Check for active child categories
        long childCount = categoryRepository.countByParentId(categoryId);
        if (childCount > 0) {
            throw new ValidationException(
                String.format("Cannot delete category with %d child categories. Delete children first.", childCount)
            );
        }

        // Soft delete: deactivate instead of hard delete
        category.setIsActive(false);
        categoryRepository.save(category);
        
        log.info("Category deactivated successfully: {}", category.getName());
    }

    /**
     * Activate category
     * @param categoryId Category ID
     * @throws ResourceNotFoundException if category not found
     */
    @Transactional
    public void activateCategory(Long categoryId) {
        log.info("Activating category ID: {}", categoryId);
        
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", categoryId));
        
        category.setIsActive(true);
        categoryRepository.save(category);
        
        log.info("Category activated successfully: {}", category.getName());
    }

    /**
     * Check if slug exists
     * @param slug Slug to check
     * @return true if slug exists
     */
    public boolean slugExists(String slug) {
        return categoryRepository.existsBySlug(slug);
    }
}
