package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * A data transfer object for a cart item.
 *
 * @param id the value for the {@code id} component
 * @param userId the value for the {@code userId} component
 * @param productId the value for the {@code productId} component
 * @param quantity the value for the {@code quantity} component
 */
@Schema(description = "A cart item")
public record CartItemDto(
        @Schema(description = "The unique identifier of the cart item", example = "1")
        Long id,
        @Schema(description = "The id of the user the cart item belongs to", example = "1")
        Long userId,
        @Schema(description = "The id of the product in the cart", example = "1")
        Long productId,
        @Schema(description = "The quantity of the product in the cart", example = "2")
        Integer quantity
) { }
