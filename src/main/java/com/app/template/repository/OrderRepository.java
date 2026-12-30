package com.app.template.repository;

import com.app.template.entity.OrderEntity;
import com.app.template.entity.OrderStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

    @EntityGraph(attributePaths = {"table", "session", "items"})
    List<OrderEntity> findByStatusInOrderByCreatedAtAsc(Collection<OrderStatus> statuses);

    @EntityGraph(attributePaths = {"table", "session", "items"})
    List<OrderEntity> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"table", "session", "items"})
    List<OrderEntity> findBySessionIdOrderByCreatedAtAsc(Long sessionId);

    @EntityGraph(attributePaths = {"table", "session", "items"})
    List<OrderEntity> findBySessionIdOrderByCreatedAtDesc(Long sessionId);

    @EntityGraph(attributePaths = {"table", "session", "items"})
    Optional<OrderEntity> findWithDetailsById(Long id);

    long countByCreatedAtGreaterThanEqual(Instant since);
    long countByStatusIn(Collection<OrderStatus> statuses);
}
