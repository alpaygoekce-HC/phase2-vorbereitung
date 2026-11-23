package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.command;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * A command for deleting all cart items.
 *
 * @param userId the value for the {@code userId} component
 */
public record DeleteAllCartItemsCommand(@NotNull @Min(1) Long userId) { }
