package com.app.template;

import com.app.template.dto.AuthDtos.LoginRequest;
import com.app.template.dto.RestaurantDtos.MenuItemRequest;
import com.app.template.dto.RestaurantDtos.PlaceOrderItemRequest;
import com.app.template.dto.RestaurantDtos.PlaceOrderRequest;
import com.app.template.entity.OrderStatus;
import com.app.template.entity.SessionStatus;
import com.app.template.entity.TableStatus;
import com.app.template.exception.AppException;
import com.app.template.service.AnalyticsService;
import com.app.template.service.AuthService;
import com.app.template.service.BillingService;
import com.app.template.service.MenuService;
import com.app.template.service.OrderService;
import com.app.template.service.StaffService;
import com.app.template.service.TableService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:scandine_test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false",
        "jwt.secret=test-signing-key-must-be-at-least-32-bytes-long!",
        "jwt.expiration-ms=3600000"
})
@Transactional
class ScanDineBackendTests {

    @Autowired private AuthService authService;
    @Autowired private MenuService menuService;
    @Autowired private TableService tableService;
    @Autowired private OrderService orderService;
    @Autowired private BillingService billingService;
    @Autowired private AnalyticsService analyticsService;
    @Autowired private StaffService staffService;

    @Test
    void seedDataAndAccountsAreReady() {
        var adminLogin = authService.login(new LoginRequest("admin@scandine.com", "admin123"));
        assertTrue(adminLogin.success());
        assertEquals("ADMIN", adminLogin.role());

        var staffLogin = authService.login(new LoginRequest("kitchen@scandine.com", "staff123"));
        assertTrue(staffLogin.success());
        assertEquals("STAFF", staffLogin.role());

        assertEquals(6, tableService.listAllTables().size());
        assertEquals(5, menuService.getPublicMenu().size());
        assertEquals(12, menuService.listAllItems().size());
        assertEquals(1, staffService.listStaff().size());
    }

    @Test
    void fullQrOrderMultiRoundPriceSnapshotKitchenAndBillingFlow() {
        var table = tableService.listActiveTables().getFirst();
        String qrToken = table.qrToken();

        var butterChicken = menuService.listAllItems().stream()
                .filter(i -> i.name().equals("Smoky Butter Chicken"))
                .findFirst().orElseThrow();
        var paneerTikka = menuService.listAllItems().stream()
                .filter(i -> i.name().equals("Charred Paneer Tikka"))
                .findFirst().orElseThrow();

        // Round 1: 1 x Smoky Butter Chicken (349) + 1 x Charred Paneer Tikka (299) = 648.00
        var order1 = orderService.placeOrderByQr(qrToken, new PlaceOrderRequest(
                List.of(
                        new PlaceOrderItemRequest(butterChicken.id(), 1),
                        new PlaceOrderItemRequest(paneerTikka.id(), 1)
                ),
                "Less spicy please"
        ));
        assertNotNull(order1.orderNumber());
        assertEquals(OrderStatus.NEW, order1.status());
        assertEquals(new BigDecimal("648.00"), order1.orderSubtotal());

        // Table automatically flips to OCCUPIED
        assertEquals(TableStatus.OCCUPIED, tableService.toTableResponse(
                tableService.getActiveByQrToken(qrToken)).status());

        // Price changes later must NOT affect already-ordered item snapshots
        menuService.updateItem(butterChicken.id(), new MenuItemRequest(
                butterChicken.categoryId(), butterChicken.name(), butterChicken.description(),
                new BigDecimal("499.00"), butterChicken.veg(), butterChicken.imageUrl(),
                true, butterChicken.bestSeller(), butterChicken.prepTimeMinutes()
        ));

        // Round 2: another 1 x Charred Paneer Tikka (299) -> same OPEN session!
        var order2 = orderService.placeOrderByQr(qrToken, new PlaceOrderRequest(
                List.of(new PlaceOrderItemRequest(paneerTikka.id(), 1)),
                ""
        ));
        assertEquals(order1.sessionId(), order2.sessionId());

        // Kitchen status transitions: NEW -> PREPARING -> READY -> SERVED
        var preparing = orderService.updateOrderStatus(order1.id(), OrderStatus.PREPARING);
        assertEquals(OrderStatus.PREPARING, preparing.status());
        var ready = orderService.updateOrderStatus(order1.id(), OrderStatus.READY);
        assertEquals(OrderStatus.READY, ready.status());
        var served = orderService.updateOrderStatus(order1.id(), OrderStatus.SERVED);
        assertEquals(OrderStatus.SERVED, served.status());

        // Invalid transition SERVED -> PREPARING is blocked
        assertThrows(AppException.class, () -> orderService.updateOrderStatus(order1.id(), OrderStatus.PREPARING));

        // Bill aggregates: 349 (snapshot!) + 2 * 299 = 947.00, 5% GST = 47.35, total = 994.35
        var bill = billingService.getBill(order1.sessionId());
        assertEquals(new BigDecimal("947.00"), bill.subtotal());
        assertEquals(new BigDecimal("47.35"), bill.taxAmount());
        assertEquals(new BigDecimal("994.35"), bill.totalAmount());
        assertEquals(2, bill.items().size()); // 2 unique dish lines

        // Mark PAID closes session and resets table back to AVAILABLE
        var paidBill = billingService.payAndCloseSession(order1.sessionId());
        assertEquals(SessionStatus.PAID, paidBill.status());
        assertNotNull(paidBill.closedAt());
        assertEquals(TableStatus.AVAILABLE, tableService.toTableResponse(
                tableService.getActiveByQrToken(qrToken)).status());

        // Analytics captures today's paid revenue & top dish
        var analytics = analyticsService.getAnalytics(7);
        assertEquals(new BigDecimal("994.35"), analytics.todayRevenue());
        assertEquals(1, analytics.paidSessionsCount());
        assertEquals(2, analytics.todayOrdersCount());
        assertEquals("Charred Paneer Tikka", analytics.topDishes().getFirst().name());
        assertEquals(2L, analytics.topDishes().getFirst().quantitySold());
    }
}
