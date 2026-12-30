package com.app.template.repository;

import com.app.template.entity.OrderItemEntity;
import com.app.template.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItemEntity, Long> {

    @Query("""
        SELECT oi.itemNameSnapshot, oi.vegSnapshot, SUM(oi.quantity), SUM(oi.unitPrice * oi.quantity)
        FROM OrderItemEntity oi
        WHERE oi.order.status <> :excludedStatus
          AND oi.order.createdAt >= :since
        GROUP BY oi.itemNameSnapshot, oi.vegSnapshot
        ORDER BY SUM(oi.quantity) DESC
    """)
    List<Object[]> findTopDishesSince(
            @Param("excludedStatus") OrderStatus excludedStatus,
            @Param("since") Instant since
    );
}
