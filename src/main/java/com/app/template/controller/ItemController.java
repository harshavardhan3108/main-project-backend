package com.app.template.controller;

import com.app.template.dto.ItemDtos.ItemRequest;
import com.app.template.dto.ItemDtos.ItemResponse;
import com.app.template.service.ItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/items")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;

    @GetMapping
    public ResponseEntity<List<ItemResponse>> list(Authentication authentication) {
        return ResponseEntity.ok(itemService.listMine(authentication.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ItemResponse> get(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(itemService.getMine(id, authentication.getName()));
    }

    @PostMapping
    public ResponseEntity<ItemResponse> create(
            @Valid @RequestBody ItemRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(itemService.create(request, authentication.getName()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ItemResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody ItemRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(itemService.update(id, request, authentication.getName()));
    }

    @PatchMapping("/{id}/toggle")
    public ResponseEntity<ItemResponse> toggle(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(itemService.toggle(id, authentication.getName()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable Long id, Authentication authentication) {
        itemService.delete(id, authentication.getName());
        return ResponseEntity.ok(Map.of("deleted", true, "id", id));
    }
}
