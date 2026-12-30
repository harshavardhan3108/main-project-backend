package com.app.template.service;

import com.app.template.dto.RestaurantDtos.SettingsRequest;
import com.app.template.dto.RestaurantDtos.SettingsResponse;
import com.app.template.entity.RestaurantSettingsEntity;
import com.app.template.repository.RestaurantSettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class SettingsService {

    private final RestaurantSettingsRepository settingsRepository;

    @Transactional
    public RestaurantSettingsEntity getOrCreateEntity() {
        return settingsRepository.findAll().stream().findFirst().orElseGet(() ->
                settingsRepository.save(RestaurantSettingsEntity.builder()
                        .restaurantName("ScanDine")
                        .tagline("Freshly Crafted, Right To Your Table")
                        .address("12 MG Road, Indiranagar, Bengaluru")
                        .phone("+91 98765 43210")
                        .taxPercent(new BigDecimal("5.00"))
                        .currencySymbol("₹")
                        .build())
        );
    }

    @Transactional
    public SettingsResponse getSettings() {
        return toResponse(getOrCreateEntity());
    }

    @Transactional
    public SettingsResponse updateSettings(SettingsRequest request) {
        RestaurantSettingsEntity entity = getOrCreateEntity();
        entity.setRestaurantName(request.restaurantName().trim());
        entity.setTagline(request.tagline() == null ? "" : request.tagline().trim());
        entity.setAddress(request.address() == null ? "" : request.address().trim());
        entity.setPhone(request.phone() == null ? "" : request.phone().trim());
        entity.setTaxPercent(request.taxPercent());
        entity.setCurrencySymbol(request.currencySymbol().trim());
        return toResponse(settingsRepository.save(entity));
    }

    public static SettingsResponse toResponse(RestaurantSettingsEntity entity) {
        return new SettingsResponse(
                entity.getId(),
                entity.getRestaurantName(),
                entity.getTagline(),
                entity.getAddress(),
                entity.getPhone(),
                entity.getTaxPercent(),
                entity.getCurrencySymbol()
        );
    }
}
