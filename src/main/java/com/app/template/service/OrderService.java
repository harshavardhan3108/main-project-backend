package com.app.template.service;

import com.app.template.dto.RestaurantDtos.OrderItemResponse;
import com.app.template.dto.RestaurantDtos.OrderResponse;
import com.app.template.dto.RestaurantDtos.PlaceOrderItemRequest;
import com.app.template.dto.RestaurantDtos.PlaceOrderRequest;
import com.app.template.dto.RestaurantDtos.SessionResponse;
import com.app.template.entity.MenuItemEntity;
import com.app.template.entity.OrderEntity;
import com.app.template.entity.OrderItemEntity;
import com.app.template.entity.OrderStatus;
import com.app.template.entity.RestaurantSettingsEntity;
import com.app.template.entity.RestaurantTableEntity;
import com.app.template.entity.SessionStatus;
import com.app.template.entity.TableSessionEntity;
import com.app.template.entity.TableStatus;
import com.app.template.exception.AppException;
import com.app.template.exception.ResourceNotFoundException;
import com.app.template.repository.MenuItemRepository;
import com.app.template.repository.OrderRepository;
import com.app.template.repository.RestaurantTableRepository;
import com.app.template.repository.TableSessionRepository;
import com.app.template.util.CodeGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class OrderService {

    private static final List<OrderStatus> ACTIVE_KITCHEN_STATUSES = List.of(
            OrderStatus.NEW, OrderStatus.PREPARING, OrderStatus.READY
    );

    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED_TRANSITIONS = Map.of(
            OrderStatus.NEW, Set.of(OrderStatus.PREPARING, OrderStatus.READY, OrderStatus.CANCELLED),
            OrderStatus.PREPARING, Set.of(OrderStatus.READY, OrderStatus.SERVED, OrderStatus.CANCELLED),
            OrderStatus.READY, Set.of(OrderStatus.SERVED),
            OrderStatus.SERVED, Set.of(),
            OrderStatus.CANCELLED, Set.of()
    );

    private final TableService tableService;
    private final SettingsService settingsService;
    private final MenuItemRepository menuItemRepository;
    private final TableSessionRepository sessionRepository;
    private final RestaurantTableRepository tableRepository;
    private final OrderRepository orderRepository;

    @Transactional
    public OrderResponse placeOrderByQr(String qrToken, PlaceOrderRequest request) {
        RestaurantTableEntity table = tableService.getActiveByQrToken(qrToken);
        TableSessionEntity session = sessionRepository
                .findFirstByTableIdAndStatusOrderByOpenedAtDesc(table.getId(), SessionStatus.OPEN)
                .orElseGet(() -> {
                    table.setStatus(TableStatus.OCCUPIED);
                    tableRepository.save(table);
                    return sessionRepository.save(TableSessionEntity.builder()
                            .sessionCode(CodeGenerator.sessionCode())
                            .table(table)
                            .status(SessionStatus.OPEN)
                            .subtotal(BigDecimal.ZERO)
                            .taxAmount(BigDecimal.ZERO)
                            .totalAmount(BigDecimal.ZERO)
                            .build());
                });

        OrderEntity order = OrderEntity.builder()
                .orderNumber(CodeGenerator.orderNumber())
                .session(session)
                .table(table)
                .status(OrderStatus.NEW)
                .customerNote(request.customerNote() == null ? "" : request.customerNote().trim())
                .items(new ArrayList<>())
                .build();

        for (PlaceOrderItemRequest reqItem : request.items()) {
            MenuItemEntity menuItem = menuItemRepository.findById(reqItem.menuItemId())
                    .orElseThrow(() -> new ResourceNotFoundException("Menu item not found: " + reqItem.menuItemId()));
            if (!menuItem.isAvailable() || !menuItem.getCategory().isActive()) {
                throw new AppException("'" + menuItem.getName() + "' is currently unavailable.");
            }
            order.getItems().add(OrderItemEntity.builder()
                    .order(order)
                    .menuItem(menuItem)
                    .itemNameSnapshot(menuItem.getName())
                    .vegSnapshot(menuItem.isVeg())
                    .quantity(reqItem.quantity())
                    .unitPrice(menuItem.getPrice())
                    .build());
        }

        OrderEntity saved = orderRepository.save(order);
        recalculateSessionTotals(session);
        return toOrderResponse(saved);
    }

    @Transactional(readOnly = true)
    public SessionResponse getOpenSessionByQr(String qrToken) {
        RestaurantTableEntity table = tableService.getActiveByQrToken(qrToken);
        RestaurantSettingsEntity settings = settingsService.getOrCreateEntity();
        return sessionRepository
                .findFirstByTableIdAndStatusOrderByOpenedAtDesc(table.getId(), SessionStatus.OPEN)
                .map(s -> toSessionResponse(s, settings.getTaxPercent()))
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getActiveKitchenOrders() {
        return orderRepository.findByStatusInOrderByCreatedAtAsc(ACTIVE_KITCHEN_STATUSES)
                .stream()
                .map(OrderService::toOrderResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(OrderService::toOrderResponse)
                .toList();
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, OrderStatus nextStatus) {
        OrderEntity order = orderRepository.findWithDetailsById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found."));

        if (order.getStatus() == nextStatus) {
            return toOrderResponse(order);
        }
        Set<OrderStatus> allowed = ALLOWED_TRANSITIONS.getOrDefault(order.getStatus(), Set.of());
        if (!allowed.contains(nextStatus)) {
            throw new AppException("Cannot change order status from " + order.getStatus() + " to " + nextStatus + ".");
        }

        order.setStatus(nextStatus);
        OrderEntity saved = orderRepository.save(order);
        recalculateSessionTotals(order.getSession());
        return toOrderResponse(saved);
    }

    @Transactional
    public TableSessionEntity recalculateSessionTotals(TableSessionEntity session) {
        RestaurantSettingsEntity settings = settingsService.getOrCreateEntity();
        List<OrderEntity> orders = orderRepository.findBySessionIdOrderByCreatedAtAsc(session.getId());

        BigDecimal subtotal = BigDecimal.ZERO;
        for (OrderEntity order : orders) {
            if (order.getStatus() == OrderStatus.CANCELLED) continue;
            for (OrderItemEntity item : order.getItems()) {
                subtotal = subtotal.add(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            }
        }

        subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
        BigDecimal taxPercent = settings.getTaxPercent() == null ? BigDecimal.ZERO : settings.getTaxPercent();
        BigDecimal taxAmount = subtotal.multiply(taxPercent)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal totalAmount = subtotal.add(taxAmount).setScale(2, RoundingMode.HALF_UP);

        session.setSubtotal(subtotal);
        session.setTaxAmount(taxAmount);
        session.setTotalAmount(totalAmount);
        return sessionRepository.save(session);
    }

    public SessionResponse toSessionResponse(TableSessionEntity session, BigDecimal taxPercent) {
        List<OrderResponse> orders = orderRepository.findBySessionIdOrderByCreatedAtDesc(session.getId())
                .stream()
                .map(OrderService::toOrderResponse)
                .toList();
        return new SessionResponse(
                session.getId(),
                session.getSessionCode(),
                session.getTable().getId(),
                session.getTable().getTableNumber(),
                session.getStatus(),
                session.getSubtotal(),
                taxPercent,
                session.getTaxAmount(),
                session.getTotalAmount(),
                session.getOpenedAt(),
                session.getClosedAt(),
                orders
        );
    }

    public static OrderResponse toOrderResponse(OrderEntity order) {
        List<OrderItemResponse> itemResponses = order.getItems().stream()
                .map(item -> {
                    BigDecimal lineTotal = item.getUnitPrice()
                            .multiply(BigDecimal.valueOf(item.getQuantity()))
                            .setScale(2, RoundingMode.HALF_UP);
                    return new OrderItemResponse(
                            item.getId(),
                            item.getMenuItem() == null ? null : item.getMenuItem().getId(),
                            item.getItemNameSnapshot(),
                            item.isVegSnapshot(),
                            item.getQuantity(),
                            item.getUnitPrice(),
                            lineTotal
                    );
                })
                .toList();

        BigDecimal orderSubtotal = itemResponses.stream()
                .map(OrderItemResponse::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        return new OrderResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getSession().getId(),
                order.getSession().getSessionCode(),
                order.getTable().getId(),
                order.getTable().getTableNumber(),
                order.getStatus(),
                order.getCustomerNote(),
                orderSubtotal,
                itemResponses,
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
}
