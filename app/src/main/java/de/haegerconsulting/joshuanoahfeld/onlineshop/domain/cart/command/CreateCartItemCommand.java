package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.command;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.Range;

/**
 * A command for creating a cart item.
 *
 * @param userId the value for the {@code userId} component
 * @param productId the value for the {@code productId} component
 * @param quantity the value for the {@code quantity} component
 */
public record CreateCartItemCommand(
        @NotNull @Min(1) Long userId,
        @NotNull @Min(1) Long productId,
        @NotNull @Range(min = 1, max = 100) Integer quantity
) { }
