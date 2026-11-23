package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.jspecify.annotations.Nullable;

/**
 * A data transfer object for an order item.
 *
 * @param id the value for the {@code id} component
 * @param orderId the value for the {@code orderId} component
 * @param productId the value for the {@code productId} component
 * @param quantity the value for the {@code quantity} component
 */
@Schema(description = "An item within an order")
public record OrderItemDto(
        @Schema(description = "The unique identifier of the order item", example = "1")
        Long id,
        @Schema(description = "The id of the order this item belongs to", example = "1")
        Long orderId,
        @Schema(description = "The id of the ordered product", example = "1")
        @Nullable Long productId,
        @Schema(description = "The quantity of the ordered product", example = "2")
        Integer quantity
) { }
