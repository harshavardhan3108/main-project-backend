package com.app.template.repository;

import com.app.template.entity.ItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ItemRepository extends JpaRepository<ItemEntity, Long> {
    List<ItemEntity> findByOwnerEmailIgnoreCaseOrderByCreatedAtDesc(String email);
    Optional<ItemEntity> findByIdAndOwnerEmailIgnoreCase(Long id, String email);
    long countByOwnerEmailIgnoreCase(String email);
}
