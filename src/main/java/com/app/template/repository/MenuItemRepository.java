package com.app.template.repository;

import com.app.template.entity.MenuItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MenuItemRepository extends JpaRepository<MenuItemEntity, Long> {
    List<MenuItemEntity> findAllByOrderByCategorySortOrderAscNameAsc();
    List<MenuItemEntity> findByCategoryIdOrderByNameAsc(Long categoryId);
    List<MenuItemEntity> findByCategoryActiveTrueOrderByCategorySortOrderAscNameAsc();
    long countByCategoryId(Long categoryId);
}
