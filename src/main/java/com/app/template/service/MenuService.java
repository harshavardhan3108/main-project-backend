package com.app.template.service;

import com.app.template.dto.RestaurantDtos.CategoryRequest;
import com.app.template.dto.RestaurantDtos.CategoryResponse;
import com.app.template.dto.RestaurantDtos.MenuItemRequest;
import com.app.template.dto.RestaurantDtos.MenuItemResponse;
import com.app.template.dto.RestaurantDtos.PublicMenuCategoryResponse;
import com.app.template.entity.MenuCategoryEntity;
import com.app.template.entity.MenuItemEntity;
import com.app.template.exception.AppException;
import com.app.template.exception.ResourceNotFoundException;
import com.app.template.repository.MenuCategoryRepository;
import com.app.template.repository.MenuItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MenuService {

    private final MenuCategoryRepository categoryRepository;
    private final MenuItemRepository menuItemRepository;

    // --- Categories ---
    @Transactional(readOnly = true)
    public List<CategoryResponse> listAllCategories() {
        return categoryRepository.findAllByOrderBySortOrderAscNameAsc()
                .stream()
                .map(MenuService::toCategoryResponse)
                .toList();
    }

    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        String name = request.name().trim();
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new AppException("A category with this name already exists.");
        }
        MenuCategoryEntity saved = categoryRepository.save(MenuCategoryEntity.builder()
                .name(name)
                .sortOrder(request.sortOrder() == null ? 0 : request.sortOrder())
                .active(request.active() == null || request.active())
                .build());
        return toCategoryResponse(saved);
    }

    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest request) {
        MenuCategoryEntity entity = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found."));
        String newName = request.name().trim();
        if (!entity.getName().equalsIgnoreCase(newName) && categoryRepository.existsByNameIgnoreCase(newName)) {
            throw new AppException("A category with this name already exists.");
        }
        entity.setName(newName);
        if (request.sortOrder() != null) {
            entity.setSortOrder(request.sortOrder());
        }
        if (request.active() != null) {
            entity.setActive(request.active());
        }
        return toCategoryResponse(categoryRepository.save(entity));
    }

    @Transactional
    public void deleteCategory(Long id) {
        MenuCategoryEntity entity = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found."));
        if (menuItemRepository.countByCategoryId(id) > 0) {
            throw new AppException("Cannot delete a category that still has menu items. Move or delete its items first.");
        }
        categoryRepository.delete(entity);
    }

    // --- Menu Items ---
    @Transactional(readOnly = true)
    public List<MenuItemResponse> listAllItems() {
        return menuItemRepository.findAllByOrderByCategorySortOrderAscNameAsc()
                .stream()
                .map(MenuService::toItemResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PublicMenuCategoryResponse> getPublicMenu() {
        List<MenuCategoryEntity> categories = categoryRepository.findByActiveTrueOrderBySortOrderAscNameAsc();
        Map<Long, List<MenuItemResponse>> itemsByCategory = menuItemRepository
                .findByCategoryActiveTrueOrderByCategorySortOrderAscNameAsc()
                .stream()
                .filter(MenuItemEntity::isAvailable)
                .map(MenuService::toItemResponse)
                .collect(Collectors.groupingBy(MenuItemResponse::categoryId));

        return categories.stream()
                .map(cat -> new PublicMenuCategoryResponse(
                        cat.getId(),
                        cat.getName(),
                        itemsByCategory.getOrDefault(cat.getId(), List.of())
                ))
                .filter(group -> !group.items().isEmpty())
                .toList();
    }

    @Transactional
    public MenuItemResponse createItem(MenuItemRequest request) {
        MenuCategoryEntity category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found."));

        MenuItemEntity saved = menuItemRepository.save(MenuItemEntity.builder()
                .category(category)
                .name(request.name().trim())
                .description(request.description() == null ? "" : request.description().trim())
                .price(request.price())
                .veg(request.veg() == null || request.veg())
                .imageUrl(request.imageUrl() == null ? "" : request.imageUrl().trim())
                .available(request.available() == null || request.available())
                .bestSeller(Boolean.TRUE.equals(request.bestSeller()))
                .prepTimeMinutes(request.prepTimeMinutes() == null ? 15 : request.prepTimeMinutes())
                .build());

        return toItemResponse(saved);
    }

    @Transactional
    public MenuItemResponse updateItem(Long id, MenuItemRequest request) {
        MenuItemEntity entity = menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found."));
        MenuCategoryEntity category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found."));

        entity.setCategory(category);
        entity.setName(request.name().trim());
        entity.setDescription(request.description() == null ? "" : request.description().trim());
        entity.setPrice(request.price());
        if (request.veg() != null) entity.setVeg(request.veg());
        entity.setImageUrl(request.imageUrl() == null ? "" : request.imageUrl().trim());
        if (request.available() != null) entity.setAvailable(request.available());
        if (request.bestSeller() != null) entity.setBestSeller(request.bestSeller());
        if (request.prepTimeMinutes() != null) entity.setPrepTimeMinutes(request.prepTimeMinutes());

        return toItemResponse(menuItemRepository.save(entity));
    }

    @Transactional
    public MenuItemResponse setAvailability(Long id, boolean available) {
        MenuItemEntity entity = menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found."));
        entity.setAvailable(available);
        return toItemResponse(menuItemRepository.save(entity));
    }

    @Transactional
    public void deleteItem(Long id) {
        MenuItemEntity entity = menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found."));
        menuItemRepository.delete(entity);
    }

    private static CategoryResponse toCategoryResponse(MenuCategoryEntity c) {
        return new CategoryResponse(c.getId(), c.getName(), c.getSortOrder(), c.isActive());
    }

    public static MenuItemResponse toItemResponse(MenuItemEntity i) {
        return new MenuItemResponse(
                i.getId(),
                i.getCategory().getId(),
                i.getCategory().getName(),
                i.getName(),
                i.getDescription(),
                i.getPrice(),
                i.isVeg(),
                i.getImageUrl(),
                i.isAvailable(),
                i.isBestSeller(),
                i.getPrepTimeMinutes()
        );
    }
}
