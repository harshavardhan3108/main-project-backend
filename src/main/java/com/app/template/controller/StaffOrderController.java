package com.app.template.controller;

import com.app.template.dto.RestaurantDtos.BillResponse;
import com.app.template.dto.RestaurantDtos.OrderResponse;
import com.app.template.dto.RestaurantDtos.OrderStatusUpdateRequest;
import com.app.template.dto.RestaurantDtos.TableResponse;
import com.app.template.service.BillingService;
import com.app.template.service.OrderService;
import com.app.template.service.TableService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/staff")
@RequiredArgsConstructor
public class StaffOrderController {

    private final OrderService orderService;
    private final TableService tableService;
    private final BillingService billingService;

    @GetMapping("/orders/active")
    public ResponseEntity<List<OrderResponse>> activeKitchenOrders() {
        return ResponseEntity.ok(orderService.getActiveKitchenOrders());
    }

    @GetMapping("/orders")
    public ResponseEntity<List<OrderResponse>> allOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @PatchMapping("/orders/{id}/status")
    public ResponseEntity<OrderResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody OrderStatusUpdateRequest request) {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, request.status()));
    }

    @GetMapping("/tables")
    public ResponseEntity<List<TableResponse>> listTables() {
        return ResponseEntity.ok(tableService.listAllTables());
    }

    @GetMapping("/sessions/{id}/bill")
    public ResponseEntity<BillResponse> getBill(@PathVariable Long id) {
        return ResponseEntity.ok(billingService.getBill(id));
    }

    @PostMapping("/sessions/{id}/pay")
    public ResponseEntity<BillResponse> payAndClose(@PathVariable Long id) {
        return ResponseEntity.ok(billingService.payAndCloseSession(id));
    }
}
