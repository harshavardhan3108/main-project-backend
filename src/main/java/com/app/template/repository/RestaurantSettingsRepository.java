package com.app.template.repository;

import com.app.template.entity.RestaurantSettingsEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RestaurantSettingsRepository extends JpaRepository<RestaurantSettingsEntity, Long> {
}
