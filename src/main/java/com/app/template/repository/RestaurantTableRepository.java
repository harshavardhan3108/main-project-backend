package com.app.template.repository;

import com.app.template.entity.RestaurantTableEntity;
import com.app.template.entity.TableStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RestaurantTableRepository extends JpaRepository<RestaurantTableEntity, Long> {
    List<RestaurantTableEntity> findAllByOrderByTableNumberAsc();
    List<RestaurantTableEntity> findByActiveTrueOrderByTableNumberAsc();
    Optional<RestaurantTableEntity> findByQrToken(String qrToken);
    Optional<RestaurantTableEntity> findByQrTokenAndActiveTrue(String qrToken);
    boolean existsByTableNumberIgnoreCase(String tableNumber);
    long countByActiveTrue();
    long countByActiveTrueAndStatus(TableStatus status);
}
