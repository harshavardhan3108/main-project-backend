package com.app.template.controller;

import com.app.template.repository.MenuItemRepository;
import com.app.template.repository.OrderRepository;
import com.app.template.repository.RestaurantTableRepository;
import com.app.template.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/health")
@RequiredArgsConstructor
public class HealthController {

    private final DataSource dataSource;
    private final UserRepository userRepository;
    private final RestaurantTableRepository tableRepository;
    private final MenuItemRepository menuItemRepository;
    private final OrderRepository orderRepository;

    @GetMapping
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "UP");
        body.put("service", "scandine-backend");
        body.put("timestamp", Instant.now().toString());

        Map<String, Object> db = new LinkedHashMap<>();
        try (Connection connection = dataSource.getConnection()) {
            boolean valid = connection.isValid(2);
            db.put("status", valid ? "UP" : "DOWN");
            db.put("database", connection.getMetaData().getDatabaseProductName());
            db.put("version", connection.getMetaData().getDatabaseProductVersion());
            db.put("usersCount", userRepository.count());
            db.put("tablesCount", tableRepository.count());
            db.put("menuItemsCount", menuItemRepository.count());
            db.put("ordersCount", orderRepository.count());
        } catch (Exception e) {
            db.put("status", "DOWN");
            db.put("error", e.getMessage());
            body.put("status", "DEGRADED");
        }
        body.put("database", db);

        return ResponseEntity.ok(body);
    }
}
