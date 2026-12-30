package com.app.template.controller;

import com.app.template.dto.AuthDtos.UserResponse;
import com.app.template.dto.RestaurantDtos.AnalyticsResponse;
import com.app.template.dto.RestaurantDtos.AvailabilityRequest;
import com.app.template.dto.RestaurantDtos.CategoryRequest;
import com.app.template.dto.RestaurantDtos.CategoryResponse;
import com.app.template.dto.RestaurantDtos.CreateStaffRequest;
import com.app.template.dto.RestaurantDtos.MenuItemRequest;
import com.app.template.dto.RestaurantDtos.MenuItemResponse;
import com.app.template.dto.RestaurantDtos.SettingsRequest;
import com.app.template.dto.RestaurantDtos.SettingsResponse;
import com.app.template.dto.RestaurantDtos.TableRequest;
import com.app.template.dto.RestaurantDtos.TableResponse;
import com.app.template.service.AnalyticsService;
import com.app.template.service.MenuService;
import com.app.template.service.SettingsService;
import com.app.template.service.StaffService;
import com.app.template.service.TableService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final MenuService menuService;
    private final TableService tableService;
    private final StaffService staffService;
    private final SettingsService settingsService;
    private final AnalyticsService analyticsService;

    // --- Categories ---
    @GetMapping("/categories")
    public ResponseEntity<List<CategoryResponse>> listCategories() {
        return ResponseEntity.ok(menuService.listAllCategories());
    }

    @PostMapping("/categories")
    public ResponseEntity<CategoryResponse> createCategory(@Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(menuService.createCategory(request));
    }

    @PutMapping("/categories/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.ok(menuService.updateCategory(id, request));
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<Map<String, Object>> deleteCategory(@PathVariable Long id) {
        menuService.deleteCategory(id);
        return ResponseEntity.ok(Map.of("deleted", true, "id", id));
    }

    // --- Menu Items ---
    @GetMapping("/menu-items")
    public ResponseEntity<List<MenuItemResponse>> listMenuItems() {
        return ResponseEntity.ok(menuService.listAllItems());
    }

    @PostMapping("/menu-items")
    public ResponseEntity<MenuItemResponse> createMenuItem(@Valid @RequestBody MenuItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(menuService.createItem(request));
    }

    @PutMapping("/menu-items/{id}")
    public ResponseEntity<MenuItemResponse> updateMenuItem(
            @PathVariable Long id,
            @Valid @RequestBody MenuItemRequest request) {
        return ResponseEntity.ok(menuService.updateItem(id, request));
    }

    @PatchMapping("/menu-items/{id}/availability")
    public ResponseEntity<MenuItemResponse> setMenuItemAvailability(
            @PathVariable Long id,
            @Valid @RequestBody AvailabilityRequest request) {
        return ResponseEntity.ok(menuService.setAvailability(id, request.available()));
    }

    @DeleteMapping("/menu-items/{id}")
    public ResponseEntity<Map<String, Object>> deleteMenuItem(@PathVariable Long id) {
        menuService.deleteItem(id);
        return ResponseEntity.ok(Map.of("deleted", true, "id", id));
    }

    // --- Tables & QR ---
    @GetMapping("/tables")
    public ResponseEntity<List<TableResponse>> listTables() {
        return ResponseEntity.ok(tableService.listAllTables());
    }

    @PostMapping("/tables")
    public ResponseEntity<TableResponse> createTable(@Valid @RequestBody TableRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tableService.createTable(request));
    }

    @PutMapping("/tables/{id}")
    public ResponseEntity<TableResponse> updateTable(
            @PathVariable Long id,
            @Valid @RequestBody TableRequest request) {
        return ResponseEntity.ok(tableService.updateTable(id, request));
    }

    @PostMapping("/tables/{id}/regenerate-qr")
    public ResponseEntity<TableResponse> regenerateQr(@PathVariable Long id) {
        return ResponseEntity.ok(tableService.regenerateQr(id));
    }

    @DeleteMapping("/tables/{id}")
    public ResponseEntity<Map<String, Object>> deleteTable(@PathVariable Long id) {
        tableService.deleteTable(id);
        return ResponseEntity.ok(Map.of("deleted", true, "id", id));
    }

    // --- Staff Accounts ---
    @GetMapping("/staff")
    public ResponseEntity<List<UserResponse>> listStaff() {
        return ResponseEntity.ok(staffService.listStaff());
    }

    @PostMapping("/staff")
    public ResponseEntity<UserResponse> createStaff(@Valid @RequestBody CreateStaffRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(staffService.createStaff(request));
    }

    @DeleteMapping("/staff/{id}")
    public ResponseEntity<Map<String, Object>> deleteStaff(@PathVariable Long id) {
        staffService.deleteStaff(id);
        return ResponseEntity.ok(Map.of("deleted", true, "id", id));
    }

    // --- Settings ---
    @GetMapping("/settings")
    public ResponseEntity<SettingsResponse> getSettings() {
        return ResponseEntity.ok(settingsService.getSettings());
    }

    @PutMapping("/settings")
    public ResponseEntity<SettingsResponse> updateSettings(@Valid @RequestBody SettingsRequest request) {
        return ResponseEntity.ok(settingsService.updateSettings(request));
    }

    // --- Analytics ---
    @GetMapping("/analytics")
    public ResponseEntity<AnalyticsResponse> getAnalytics(@RequestParam(defaultValue = "7") int days) {
        return ResponseEntity.ok(analyticsService.getAnalytics(days));
    }
}
