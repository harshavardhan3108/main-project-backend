package com.app.template.repository;

import com.app.template.entity.SessionStatus;
import com.app.template.entity.TableSessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface TableSessionRepository extends JpaRepository<TableSessionEntity, Long> {
    Optional<TableSessionEntity> findFirstByTableIdAndStatusOrderByOpenedAtDesc(Long tableId, SessionStatus status);
    List<TableSessionEntity> findByStatusOrderByOpenedAtDesc(SessionStatus status);
    List<TableSessionEntity> findByStatusAndClosedAtGreaterThanEqualOrderByClosedAtAsc(SessionStatus status, Instant since);
}
