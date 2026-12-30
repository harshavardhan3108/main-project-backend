package com.app.template.service;

import com.app.template.dto.RestaurantDtos.AnalyticsResponse;
import com.app.template.dto.RestaurantDtos.DailySalesPoint;
import com.app.template.dto.RestaurantDtos.TopDishPoint;
import com.app.template.entity.OrderStatus;
import com.app.template.entity.SessionStatus;
import com.app.template.entity.TableSessionEntity;
import com.app.template.entity.TableStatus;
import com.app.template.repository.OrderItemRepository;
import com.app.template.repository.OrderRepository;
import com.app.template.repository.RestaurantTableRepository;
import com.app.template.repository.TableSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

    private final TableSessionRepository sessionRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final RestaurantTableRepository tableRepository;

    @Transactional(readOnly = true)
    public AnalyticsResponse getAnalytics(int days) {
        int clampedDays = Math.max(1, Math.min(days, 90));
        LocalDate today = LocalDate.now(ZONE);
        LocalDate startDate = today.minusDays(clampedDays - 1L);

        Instant todayStart = today.atStartOfDay(ZONE).toInstant();
        Instant periodStart = startDate.atStartOfDay(ZONE).toInstant();

        List<TableSessionEntity> paidSessions =
                sessionRepository.findByStatusAndClosedAtGreaterThanEqualOrderByClosedAtAsc(SessionStatus.PAID, periodStart);

        Map<LocalDate, BigDecimal> revenueByDate = new LinkedHashMap<>();
        Map<LocalDate, Integer> countByDate = new LinkedHashMap<>();
        for (int i = 0; i < clampedDays; i++) {
            LocalDate d = startDate.plusDays(i);
            revenueByDate.put(d, BigDecimal.ZERO);
            countByDate.put(d, 0);
        }

        BigDecimal todayRevenue = BigDecimal.ZERO;
        BigDecimal periodRevenue = BigDecimal.ZERO;
        for (TableSessionEntity s : paidSessions) {
            if (s.getClosedAt() == null) continue;
            LocalDate d = s.getClosedAt().atZone(ZONE).toLocalDate();
            BigDecimal total = s.getTotalAmount() == null ? BigDecimal.ZERO : s.getTotalAmount();
            periodRevenue = periodRevenue.add(total);
            if (d.equals(today)) {
                todayRevenue = todayRevenue.add(total);
            }
            if (revenueByDate.containsKey(d)) {
                revenueByDate.put(d, revenueByDate.get(d).add(total));
                countByDate.put(d, countByDate.get(d) + 1);
            }
        }

        List<DailySalesPoint> dailySales = new ArrayList<>();
        revenueByDate.forEach((date, rev) -> dailySales.add(new DailySalesPoint(
                date.toString(),
                rev.setScale(2, RoundingMode.HALF_UP),
                countByDate.get(date)
        )));

        List<TopDishPoint> topDishes = orderItemRepository.findTopDishesSince(OrderStatus.CANCELLED, periodStart)
                .stream()
                .limit(6)
                .map(row -> new TopDishPoint(
                        (String) row[0],
                        Boolean.TRUE.equals(row[1]),
                        ((Number) row[2]).longValue(),
                        new BigDecimal(row[3].toString()).setScale(2, RoundingMode.HALF_UP)
                ))
                .toList();

        long todayOrdersCount = orderRepository.countByCreatedAtGreaterThanEqual(todayStart);
        long activeOrdersCount = orderRepository.countByStatusIn(List.of(OrderStatus.NEW, OrderStatus.PREPARING, OrderStatus.READY));
        long activeTablesCount = tableRepository.countByActiveTrueAndStatus(TableStatus.OCCUPIED);
        long totalTablesCount = tableRepository.countByActiveTrue();

        return new AnalyticsResponse(
                clampedDays,
                todayRevenue.setScale(2, RoundingMode.HALF_UP),
                periodRevenue.setScale(2, RoundingMode.HALF_UP),
                todayOrdersCount,
                activeOrdersCount,
                activeTablesCount,
                totalTablesCount,
                paidSessions.size(),
                dailySales,
                topDishes
        );
    }
}
