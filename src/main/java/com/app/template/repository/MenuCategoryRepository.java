package com.app.template.repository;

import com.app.template.entity.MenuCategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MenuCategoryRepository extends JpaRepository<MenuCategoryEntity, Long> {
    List<MenuCategoryEntity> findAllByOrderBySortOrderAscNameAsc();
    List<MenuCategoryEntity> findByActiveTrueOrderBySortOrderAscNameAsc();
    boolean existsByNameIgnoreCase(String name);
}
