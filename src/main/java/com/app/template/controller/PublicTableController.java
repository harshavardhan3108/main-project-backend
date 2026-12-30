package com.app.template.controller;

import com.app.template.dto.RestaurantDtos.OrderResponse;
import com.app.template.dto.RestaurantDtos.PlaceOrderRequest;
import com.app.template.dto.RestaurantDtos.PublicTablePageResponse;
import com.app.template.dto.RestaurantDtos.SessionResponse;
import com.app.template.dto.RestaurantDtos.SettingsResponse;
import com.app.template.entity.RestaurantTableEntity;
import com.app.template.service.MenuService;
import com.app.template.service.OrderService;
import com.app.template.service.SettingsService;
import com.app.template.service.TableService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/public")
@RequiredArgsConstructor
public class PublicTableController {

    private final SettingsService settingsService;
    private final MenuService menuService;
    private final TableService tableService;
    private final OrderService orderService;

    @GetMapping("/restaurant")
    public ResponseEntity<SettingsResponse> getRestaurantInfo() {
        return ResponseEntity.ok(settingsService.getSettings());
    }

    @GetMapping("/menu")
    public ResponseEntity<?> getPublicMenu() {
        return ResponseEntity.ok(Map.of(
                "restaurant", settingsService.getSettings(),
                "categories", menuService.getPublicMenu()
        ));
    }

    @GetMapping("/tables")
    public ResponseEntity<?> listActiveTablesForDemo() {
        return ResponseEntity.ok(tableService.listActiveTables());
    }

    @GetMapping("/tables/{qrToken}")
    public ResponseEntity<PublicTablePageResponse> getTablePage(@PathVariable String qrToken) {
        RestaurantTableEntity table = tableService.getActiveByQrToken(qrToken);
        return ResponseEntity.ok(new PublicTablePageResponse(
                settingsService.getSettings(),
                tableService.toTableResponse(table),
                menuService.getPublicMenu(),
                orderService.getOpenSessionByQr(qrToken)
        ));
    }

    @PostMapping("/tables/{qrToken}/orders")
    public ResponseEntity<OrderResponse> placeOrder(
            @PathVariable String qrToken,
            @Valid @RequestBody PlaceOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderService.placeOrderByQr(qrToken, request));
    }

    @GetMapping("/tables/{qrToken}/session")
    public ResponseEntity<?> getCurrentSession(@PathVariable String qrToken) {
        SessionResponse session = orderService.getOpenSessionByQr(qrToken);
        if (session == null) {
            return ResponseEntity.ok(Map.of("hasOpenSession", false));
        }
        return ResponseEntity.ok(Map.of("hasOpenSession", true, "session", session));
    }
}
