package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.command;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * A command for deleting a cart item.
 *
 * @param id the value for the {@code id} component
 */
public record DeleteCartItemCommand(@NotNull @Min(1) Long id) { }
