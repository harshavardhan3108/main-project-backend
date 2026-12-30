package com.app.template.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public final class ItemDtos {

    private ItemDtos() {}

    public record ItemRequest(
            @NotBlank(message = "Title is required")
            @Size(max = 160, message = "Title must be at most 160 characters")
            String title,

            @Size(max = 1000, message = "Description must be at most 1000 characters")
            String description,

            Boolean completed
    ) {}

    public record ItemResponse(
            Long id,
            String title,
            String description,
            boolean completed,
            Instant createdAt,
            Instant updatedAt
    ) {}
}
