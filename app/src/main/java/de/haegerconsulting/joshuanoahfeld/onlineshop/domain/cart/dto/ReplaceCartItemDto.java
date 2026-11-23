package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.Range;

/**
 * A data transfer object for replacing a cart item.
 *
 * @param productId the value for the {@code productId} component
 * @param quantity the value for the {@code quantity} component
 */
@Schema(description = "Data to replace an existing cart item's mutable fields")
public record ReplaceCartItemDto(
        @Schema(description = "The new id of the product in the cart", example = "1")
        @NotNull @Min(1) Long productId,
        @Schema(
                description = "The new quantity of the product in the cart. Must not exceed "
                        + "the product's available stock.",
                example = "2"
        )
        @NotNull @Range(min = 1, max = 100) Integer quantity
) { }
