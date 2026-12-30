package com.app.template.dto;

import com.app.template.entity.OrderStatus;
import com.app.template.entity.SessionStatus;
import com.app.template.entity.TableStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class RestaurantDtos {

    private RestaurantDtos() {}

    // --- Settings ---
    public record SettingsRequest(
            @NotBlank(message = "Restaurant name is required")
            @Size(max = 120, message = "Restaurant name must be at most 120 characters")
            String restaurantName,

            @Size(max = 255)
            String tagline,

            @Size(max = 300)
            String address,

            @Size(max = 30)
            String phone,

            @NotNull(message = "Tax percent is required")
            @DecimalMin(value = "0.00", message = "Tax percent cannot be negative")
            @DecimalMax(value = "50.00", message = "Tax percent must be 50 or less")
            BigDecimal taxPercent,

            @NotBlank(message = "Currency symbol is required")
            @Size(max = 8)
            String currencySymbol
    ) {}

    public record SettingsResponse(
            Long id,
            String restaurantName,
            String tagline,
            String address,
            String phone,
            BigDecimal taxPercent,
            String currencySymbol
    ) {}

    // --- Categories ---
    public record CategoryRequest(
            @NotBlank(message = "Category name is required")
            @Size(max = 80, message = "Category name must be at most 80 characters")
            String name,

            @Min(value = 0, message = "Sort order cannot be negative")
            Integer sortOrder,

            Boolean active
    ) {}

    public record CategoryResponse(
            Long id,
            String name,
            int sortOrder,
            boolean active
    ) {}

    // --- Menu Items ---
    public record MenuItemRequest(
            @NotNull(message = "Category is required")
            Long categoryId,

            @NotBlank(message = "Dish name is required")
            @Size(max = 120, message = "Dish name must be at most 120 characters")
            String name,

            @Size(max = 400)
            String description,

            @NotNull(message = "Price is required")
            @DecimalMin(value = "1.00", message = "Price must be at least 1.00")
            BigDecimal price,

            Boolean veg,

            @Size(max = 500)
            String imageUrl,

            Boolean available,

            Boolean bestSeller,

            @Min(value = 1, message = "Prep time must be at least 1 minute")
            @Max(value = 180, message = "Prep time must be at most 180 minutes")
            Integer prepTimeMinutes
    ) {}

    public record MenuItemResponse(
            Long id,
            Long categoryId,
            String categoryName,
            String name,
            String description,
            BigDecimal price,
            boolean veg,
            String imageUrl,
            boolean available,
            boolean bestSeller,
            int prepTimeMinutes
    ) {}

    public record AvailabilityRequest(
            @NotNull(message = "Available flag is required")
            Boolean available
    ) {}

    public record PublicMenuCategoryResponse(
            Long id,
            String name,
            List<MenuItemResponse> items
    ) {}

    // --- Tables ---
    public record TableRequest(
            @NotBlank(message = "Table number is required")
            @Size(max = 20, message = "Table number must be at most 20 characters")
            String tableNumber,

            @Size(max = 60)
            String label,

            Boolean active
    ) {}

    public record TableResponse(
            Long id,
            String tableNumber,
            String label,
            String qrToken,
            TableStatus status,
            boolean active,
            Long openSessionId,
            String openSessionCode,
            BigDecimal openSessionTotal,
            int openOrdersCount
    ) {}

    // --- Orders & Sessions ---
    public record PlaceOrderItemRequest(
            @NotNull(message = "Menu item ID is required")
            Long menuItemId,

            @Min(value = 1, message = "Quantity must be at least 1")
            @Max(value = 50, message = "Quantity cannot exceed 50 per line")
            int quantity
    ) {}

    public record PlaceOrderRequest(
            @NotEmpty(message = "Please add at least one dish to your order")
            @Valid
            List<PlaceOrderItemRequest> items,

            @Size(max = 300, message = "Note must be at most 300 characters")
            String customerNote
    ) {}

    public record OrderStatusUpdateRequest(
            @NotNull(message = "Status is required")
            OrderStatus status
    ) {}

    public record OrderItemResponse(
            Long id,
            Long menuItemId,
            String name,
            boolean veg,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal lineTotal
    ) {}

    public record OrderResponse(
            Long id,
            String orderNumber,
            Long sessionId,
            String sessionCode,
            Long tableId,
            String tableNumber,
            OrderStatus status,
            String customerNote,
            BigDecimal orderSubtotal,
            List<OrderItemResponse> items,
            Instant createdAt,
            Instant updatedAt
    ) {}

    public record SessionResponse(
            Long id,
            String sessionCode,
            Long tableId,
            String tableNumber,
            SessionStatus status,
            BigDecimal subtotal,
            BigDecimal taxPercent,
            BigDecimal taxAmount,
            BigDecimal totalAmount,
            Instant openedAt,
            Instant closedAt,
            List<OrderResponse> orders
    ) {}

    public record PublicTablePageResponse(
            SettingsResponse restaurant,
            TableResponse table,
            List<PublicMenuCategoryResponse> menu,
            SessionResponse currentSession
    ) {}

    // --- Billing ---
    public record BillLineItem(
            String name,
            boolean veg,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal lineTotal
    ) {}

    public record BillResponse(
            Long sessionId,
            String sessionCode,
            String tableNumber,
            SessionStatus status,
            SettingsResponse restaurant,
            List<BillLineItem> items,
            BigDecimal subtotal,
            BigDecimal taxPercent,
            BigDecimal taxAmount,
            BigDecimal totalAmount,
            Instant openedAt,
            Instant closedAt
    ) {}

    // --- Staff ---
    public record CreateStaffRequest(
            @NotBlank(message = "Name is required")
            @Size(min = 2, max = 120)
            String name,

            @NotBlank(message = "Email is required")
            @Email(message = "Please enter a valid email address")
            String email,

            @NotBlank(message = "Password is required")
            @Size(min = 6, max = 120, message = "Password must be at least 6 characters")
            String password
    ) {}

    // --- Analytics ---
    public record DailySalesPoint(
            String date,
            BigDecimal revenue,
            int sessionsCount
    ) {}

    public record TopDishPoint(
            String name,
            boolean veg,
            long quantitySold,
            BigDecimal revenue
    ) {}

    public record AnalyticsResponse(
            int days,
            BigDecimal todayRevenue,
            BigDecimal periodRevenue,
            long todayOrdersCount,
            long activeOrdersCount,
            long activeTablesCount,
            long totalTablesCount,
            long paidSessionsCount,
            List<DailySalesPoint> dailySales,
            List<TopDishPoint> topDishes
    ) {}
}
