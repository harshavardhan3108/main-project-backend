package com.app.template.service;

import com.app.template.dto.ItemDtos.ItemRequest;
import com.app.template.dto.ItemDtos.ItemResponse;
import com.app.template.entity.ItemEntity;
import com.app.template.entity.UserEntity;
import com.app.template.exception.ResourceNotFoundException;
import com.app.template.repository.ItemRepository;
import com.app.template.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemRepository itemRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<ItemResponse> listMine(String email) {
        return itemRepository.findByOwnerEmailIgnoreCaseOrderByCreatedAtDesc(email)
                .stream()
                .map(ItemService::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ItemResponse getMine(Long id, String email) {
        ItemEntity item = itemRepository.findByIdAndOwnerEmailIgnoreCase(id, email)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found."));
        return toResponse(item);
    }

    @Transactional
    public ItemResponse create(ItemRequest request, String email) {
        UserEntity owner = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        ItemEntity saved = itemRepository.save(ItemEntity.builder()
                .title(request.title().trim())
                .description(request.description() == null ? "" : request.description().trim())
                .completed(Boolean.TRUE.equals(request.completed()))
                .owner(owner)
                .build());

        return toResponse(saved);
    }

    @Transactional
    public ItemResponse update(Long id, ItemRequest request, String email) {
        ItemEntity item = itemRepository.findByIdAndOwnerEmailIgnoreCase(id, email)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found."));

        item.setTitle(request.title().trim());
        item.setDescription(request.description() == null ? "" : request.description().trim());
        if (request.completed() != null) {
            item.setCompleted(request.completed());
        }

        return toResponse(itemRepository.save(item));
    }

    @Transactional
    public ItemResponse toggle(Long id, String email) {
        ItemEntity item = itemRepository.findByIdAndOwnerEmailIgnoreCase(id, email)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found."));
        item.setCompleted(!item.isCompleted());
        return toResponse(itemRepository.save(item));
    }

    @Transactional
    public void delete(Long id, String email) {
        ItemEntity item = itemRepository.findByIdAndOwnerEmailIgnoreCase(id, email)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found."));
        itemRepository.delete(item);
    }

    private static ItemResponse toResponse(ItemEntity item) {
        return new ItemResponse(
                item.getId(),
                item.getTitle(),
                item.getDescription(),
                item.isCompleted(),
                item.getCreatedAt(),
                item.getUpdatedAt()
        );
    }
}
