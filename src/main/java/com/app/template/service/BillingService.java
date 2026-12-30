package com.app.template.service;

import com.app.template.dto.RestaurantDtos.BillLineItem;
import com.app.template.dto.RestaurantDtos.BillResponse;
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
import com.app.template.repository.OrderRepository;
import com.app.template.repository.RestaurantTableRepository;
import com.app.template.repository.TableSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BillingService {

    private final TableSessionRepository sessionRepository;
    private final RestaurantTableRepository tableRepository;
    private final OrderRepository orderRepository;
    private final OrderService orderService;
    private final SettingsService settingsService;

    @Transactional(readOnly = true)
    public BillResponse getBill(Long sessionId) {
        TableSessionEntity session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Dining session not found."));
        return buildBillResponse(session);
    }

    @Transactional
    public BillResponse payAndCloseSession(Long sessionId) {
        TableSessionEntity session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Dining session not found."));
        if (session.getStatus() == SessionStatus.PAID) {
            throw new AppException("This session is already paid and closed.");
        }

        orderService.recalculateSessionTotals(session);
        session.setStatus(SessionStatus.PAID);
        session.setClosedAt(Instant.now());
        sessionRepository.save(session);

        // Reset table so next guests can scan & start a fresh session
        RestaurantTableEntity table = session.getTable();
        table.setStatus(TableStatus.AVAILABLE);
        tableRepository.save(table);

        return buildBillResponse(session);
    }

    private BillResponse buildBillResponse(TableSessionEntity session) {
        RestaurantSettingsEntity settings = settingsService.getOrCreateEntity();
        List<OrderEntity> orders = orderRepository.findBySessionIdOrderByCreatedAtAsc(session.getId());

        // Aggregate identical (name + unitPrice) across multiple order rounds into one clean receipt line
        Map<String, BillLineItem> aggregated = new LinkedHashMap<>();
        for (OrderEntity order : orders) {
            if (order.getStatus() == OrderStatus.CANCELLED) continue;
            for (OrderItemEntity item : order.getItems()) {
                String key = item.getItemNameSnapshot() + "|" + item.getUnitPrice().toPlainString();
                BillLineItem existing = aggregated.get(key);
                int qty = item.getQuantity() + (existing == null ? 0 : existing.quantity());
                BigDecimal lineTotal = item.getUnitPrice()
                        .multiply(BigDecimal.valueOf(qty))
                        .setScale(2, RoundingMode.HALF_UP);
                aggregated.put(key, new BillLineItem(
                        item.getItemNameSnapshot(),
                        item.isVegSnapshot(),
                        qty,
                        item.getUnitPrice(),
                        lineTotal
                ));
            }
        }

        return new BillResponse(
                session.getId(),
                session.getSessionCode(),
                session.getTable().getTableNumber(),
                session.getStatus(),
                SettingsService.toResponse(settings),
                List.copyOf(aggregated.values()),
                session.getSubtotal(),
                settings.getTaxPercent(),
                session.getTaxAmount(),
                session.getTotalAmount(),
                session.getOpenedAt(),
                session.getClosedAt()
        );
    }
}
