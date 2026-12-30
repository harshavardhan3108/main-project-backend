package com.app.template.service;

import com.app.template.dto.RestaurantDtos.TableRequest;
import com.app.template.dto.RestaurantDtos.TableResponse;
import com.app.template.entity.OrderStatus;
import com.app.template.entity.RestaurantTableEntity;
import com.app.template.entity.SessionStatus;
import com.app.template.entity.TableSessionEntity;
import com.app.template.entity.TableStatus;
import com.app.template.exception.AppException;
import com.app.template.exception.ResourceNotFoundException;
import com.app.template.repository.OrderRepository;
import com.app.template.repository.RestaurantTableRepository;
import com.app.template.repository.TableSessionRepository;
import com.app.template.util.CodeGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TableService {

    private final RestaurantTableRepository tableRepository;
    private final TableSessionRepository sessionRepository;
    private final OrderRepository orderRepository;

    @Transactional(readOnly = true)
    public List<TableResponse> listAllTables() {
        return tableRepository.findAllByOrderByTableNumberAsc()
                .stream()
                .map(this::toTableResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TableResponse> listActiveTables() {
        return tableRepository.findByActiveTrueOrderByTableNumberAsc()
                .stream()
                .map(this::toTableResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RestaurantTableEntity getActiveByQrToken(String qrToken) {
        return tableRepository.findByQrTokenAndActiveTrue(qrToken.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Invalid or inactive table QR code."));
    }

    @Transactional
    public TableResponse createTable(TableRequest request) {
        String number = request.tableNumber().trim().toUpperCase();
        if (tableRepository.existsByTableNumberIgnoreCase(number)) {
            throw new AppException("Table " + number + " already exists.");
        }
        RestaurantTableEntity saved = tableRepository.save(RestaurantTableEntity.builder()
                .tableNumber(number)
                .label(request.label() == null ? "" : request.label().trim())
                .qrToken(CodeGenerator.qrToken(number))
                .status(TableStatus.AVAILABLE)
                .active(request.active() == null || request.active())
                .build());
        return toTableResponse(saved);
    }

    @Transactional
    public TableResponse updateTable(Long id, TableRequest request) {
        RestaurantTableEntity entity = tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found."));
        String newNumber = request.tableNumber().trim().toUpperCase();
        if (!entity.getTableNumber().equalsIgnoreCase(newNumber)
                && tableRepository.existsByTableNumberIgnoreCase(newNumber)) {
            throw new AppException("Table " + newNumber + " already exists.");
        }
        entity.setTableNumber(newNumber);
        entity.setLabel(request.label() == null ? "" : request.label().trim());
        if (request.active() != null) {
            entity.setActive(request.active());
        }
        return toTableResponse(tableRepository.save(entity));
    }

    @Transactional
    public TableResponse regenerateQr(Long id) {
        RestaurantTableEntity entity = tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found."));
        entity.setQrToken(CodeGenerator.qrToken(entity.getTableNumber()));
        return toTableResponse(tableRepository.save(entity));
    }

    @Transactional
    public void deleteTable(Long id) {
        RestaurantTableEntity entity = tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found."));
        if (sessionRepository.findFirstByTableIdAndStatusOrderByOpenedAtDesc(id, SessionStatus.OPEN).isPresent()) {
            throw new AppException("Cannot delete a table with an open dining session.");
        }
        tableRepository.delete(entity);
    }

    public TableResponse toTableResponse(RestaurantTableEntity table) {
        Optional<TableSessionEntity> openSession =
                sessionRepository.findFirstByTableIdAndStatusOrderByOpenedAtDesc(table.getId(), SessionStatus.OPEN);

        if (openSession.isPresent()) {
            TableSessionEntity s = openSession.get();
            int orderCount = (int) orderRepository.findBySessionIdOrderByCreatedAtAsc(s.getId())
                    .stream()
                    .filter(o -> o.getStatus() != OrderStatus.CANCELLED)
                    .count();
            return new TableResponse(
                    table.getId(),
                    table.getTableNumber(),
                    table.getLabel(),
                    table.getQrToken(),
                    table.getStatus(),
                    table.isActive(),
                    s.getId(),
                    s.getSessionCode(),
                    s.getTotalAmount(),
                    orderCount
            );
        }

        return new TableResponse(
                table.getId(),
                table.getTableNumber(),
                table.getLabel(),
                table.getQrToken(),
                table.getStatus(),
                table.isActive(),
                null,
                null,
                BigDecimal.ZERO,
                0
        );
    }
}
